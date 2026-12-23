package io.github.pvictor728.petfera.equipe;

import io.github.pvictor728.petfera.animal.Animal;
import io.github.pvictor728.petfera.animal.AnimalRepository;
import io.github.pvictor728.petfera.erro.ConflitoException;
import io.github.pvictor728.petfera.erro.NaoEncontradoException;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class TratadorService {

    private final TratadorRepository repository;
    private final AnimalRepository animais;

    public TratadorService(TratadorRepository repository, AnimalRepository animais) {
        this.repository = repository;
        this.animais = animais;
    }

    public List<TratadorResposta> listar() {
        return repository.findAll(Sort.by("nome")).stream().map(TratadorResposta::de).toList();
    }

    public TratadorResposta buscar(Long id) {
        return TratadorResposta.de(obter(id));
    }

    @Transactional
    public TratadorResposta cadastrar(DadosTratador dados) {
        return TratadorResposta.de(repository.save(new Tratador(dados.nome(), dados.nivel())));
    }

    @Transactional
    public TratadorResposta atualizar(Long id, DadosTratador dados) {
        Tratador tratador = obterComTrava(id);
        List<String> semCuidador = animais.findByTratadorOrderByNome(tratador).stream()
                .filter(animal -> !dados.nivel().atende(animal.nivelMinimo()))
                .map(Animal::getNome)
                .toList();
        if (!semCuidador.isEmpty()) {
            throw new ConflitoException("O nível " + dados.nivel() + " não permite cuidar de "
                    + String.join(", ", semCuidador) + ". Troque antes o tratador.");
        }
        tratador.atualizar(dados.nome(), dados.nivel());
        return TratadorResposta.de(tratador);
    }

    @Transactional
    public void remover(Long id) {
        Tratador tratador = obter(id);
        long total = animais.countByTratador(tratador);
        if (total > 0) {
            throw new ConflitoException(
                    tratador.getNome() + " ainda cuida de " + total + (total == 1 ? " animal" : " animais"));
        }
        repository.delete(tratador);
    }

    public Tratador obter(Long id) {
        return repository.findById(id).orElseThrow(() -> naoEncontrado(id));
    }

    // Impede que o nível mude enquanto o tratador recebe um animal.
    public Tratador obterComTrava(Long id) {
        return repository.buscarComTrava(id).orElseThrow(() -> naoEncontrado(id));
    }

    private static NaoEncontradoException naoEncontrado(Long id) {
        return new NaoEncontradoException("Tratador " + id + " não encontrado");
    }
}
