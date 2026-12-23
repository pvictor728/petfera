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
@RequestMapping("/tratadores")
public class TratadorController {

    private final TratadorService service;
    private final AnimalService animais;

    public TratadorController(TratadorService service, AnimalService animais) {
        this.service = service;
        this.animais = animais;
    }

    @GetMapping
    public List<TratadorResposta> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public TratadorResposta buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @GetMapping("/{id}/animais")
    public List<AnimalResposta> listarAnimais(@PathVariable Long id) {
        return animais.listarPorTratador(id);
    }

    @PostMapping
    public ResponseEntity<TratadorResposta> cadastrar(@Valid @RequestBody DadosTratador dados) {
        TratadorResposta criado = service.cadastrar(dados);
        return ResponseEntity.created(URI.create("/tratadores/" + criado.id())).body(criado);
    }

    @PutMapping("/{id}")
    public TratadorResposta atualizar(@PathVariable Long id, @Valid @RequestBody DadosTratador dados) {
        return service.atualizar(id, dados);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable Long id) {
        service.remover(id);
    }
}
