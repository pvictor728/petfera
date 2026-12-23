package io.github.pvictor728.petfera.animal;

import io.github.pvictor728.petfera.equipe.Tratador;
import io.github.pvictor728.petfera.equipe.TratadorService;
import io.github.pvictor728.petfera.equipe.Veterinario;
import io.github.pvictor728.petfera.equipe.VeterinarioService;
import io.github.pvictor728.petfera.erro.NaoEncontradoException;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AnimalService {

    private final AnimalRepository repository;
    private final VeterinarioService veterinarios;
    private final TratadorService tratadores;

    public AnimalService(AnimalRepository repository, VeterinarioService veterinarios, TratadorService tratadores) {
        this.repository = repository;
        this.veterinarios = veterinarios;
        this.tratadores = tratadores;
    }

    public Pagina<AnimalResposta> listar(FiltroAnimal filtro, int pagina, int tamanho) {
        PageRequest pedido = PageRequest.of(pagina, tamanho, Sort.by("nome", "id"));
        return Pagina.de(repository.findAll(filtro.comoConsulta(), pedido).map(AnimalResposta::de));
    }

    public List<AnimalResposta> listarPorVeterinario(Long id) {
        return repository.findByVeterinarioOrderByNome(veterinarios.obter(id)).stream()
                .map(AnimalResposta::de)
                .toList();
    }

    public List<AnimalResposta> listarPorTratador(Long id) {
        return repository.findByTratadorOrderByNome(tratadores.obter(id)).stream()
                .map(AnimalResposta::de)
                .toList();
    }

    public AnimalResposta buscar(Long id) {
        return AnimalResposta.de(obter(id));
    }

    @Transactional
    public AnimalResposta cadastrar(DadosAnimal dados) {
        Veterinario veterinario = veterinarios.obter(dados.veterinarioId());
        Tratador tratador = tratadores.obterComTrava(dados.tratadorId());
        return AnimalResposta.de(repository.save(Animal.novo(dados, veterinario, tratador)));
    }

    @Transactional
    public AnimalResposta atualizar(Long id, DadosAnimal dados) {
        // A trava vem antes da leitura do animal, para o nível lido ser o atual.
        Tratador tratador = tratadores.obterComTrava(dados.tratadorId());
        Animal animal = obter(id);
        animal.atualizar(dados, veterinarios.obter(dados.veterinarioId()), tratador);
        return AnimalResposta.de(animal);
    }

    @Transactional
    public void remover(Long id) {
        repository.delete(obter(id));
    }

    private Animal obter(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Animal " + id + " não encontrado"));
    }
}
