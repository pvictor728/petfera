package io.github.pvictor728.petfera.equipe;

import io.github.pvictor728.petfera.animal.AnimalResposta;
import io.github.pvictor728.petfera.animal.AnimalService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/veterinarios")
public class VeterinarioController {

    private final VeterinarioService service;
    private final AnimalService animais;

    public VeterinarioController(VeterinarioService service, AnimalService animais) {
        this.service = service;
        this.animais = animais;
    }

    @GetMapping
    public List<VeterinarioResposta> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public VeterinarioResposta buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @GetMapping("/{id}/animais")
    public List<AnimalResposta> listarAnimais(@PathVariable Long id) {
        return animais.listarPorVeterinario(id);
    }

    @PostMapping
    public ResponseEntity<VeterinarioResposta> cadastrar(@Valid @RequestBody DadosVeterinario dados) {
        VeterinarioResposta criado = service.cadastrar(dados);
        return ResponseEntity.created(URI.create("/veterinarios/" + criado.id())).body(criado);
    }

    @PutMapping("/{id}")
    public VeterinarioResposta atualizar(@PathVariable Long id, @Valid @RequestBody DadosVeterinario dados) {
        return service.atualizar(id, dados);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable Long id) {
        service.remover(id);
    }
}
