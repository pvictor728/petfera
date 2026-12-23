package io.github.pvictor728.petfera.equipe;

import io.github.pvictor728.petfera.animal.AnimalRepository;
import io.github.pvictor728.petfera.erro.ConflitoException;
import io.github.pvictor728.petfera.erro.NaoEncontradoException;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class VeterinarioService {

    private final VeterinarioRepository repository;
    private final AnimalRepository animais;

    public VeterinarioService(VeterinarioRepository repository, AnimalRepository animais) {
        this.repository = repository;
        this.animais = animais;
    }

    public List<VeterinarioResposta> listar() {
        return repository.findAll(Sort.by("nome")).stream().map(VeterinarioResposta::de).toList();
    }

    public VeterinarioResposta buscar(Long id) {
        return VeterinarioResposta.de(obter(id));
    }

    @Transactional
    public VeterinarioResposta cadastrar(DadosVeterinario dados) {
        exigirCrmvLivre(dados.crmv());
        return VeterinarioResposta.de(repository.save(new Veterinario(dados.nome(), dados.crmv())));
    }

    @Transactional
    public VeterinarioResposta atualizar(Long id, DadosVeterinario dados) {
        Veterinario veterinario = obter(id);
        if (!veterinario.getCrmv().equals(dados.crmv())) {
            exigirCrmvLivre(dados.crmv());
        }
        veterinario.atualizar(dados.nome(), dados.crmv());
        return VeterinarioResposta.de(veterinario);
    }

    @Transactional
    public void remover(Long id) {
        Veterinario veterinario = obter(id);
        long total = animais.countByVeterinario(veterinario);
        if (total > 0) {
            throw new ConflitoException(
                    veterinario.getNome() + " ainda cuida de " + total + (total == 1 ? " animal" : " animais"));
        }
        repository.delete(veterinario);
    }

    public Veterinario obter(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Veterinário " + id + " não encontrado"));
    }

    private void exigirCrmvLivre(String crmv) {
        if (repository.existsByCrmv(crmv)) {
            throw new ConflitoException(crmv + " já cadastrado");
        }
    }
}
