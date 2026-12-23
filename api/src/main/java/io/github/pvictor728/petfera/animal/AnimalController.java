package io.github.pvictor728.petfera.animal;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.net.URI;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/animais")
public class AnimalController {

    private final AnimalService service;

    public AnimalController(AnimalService service) {
        this.service = service;
    }

    @GetMapping
    public Pagina<AnimalResposta> listar(
            @RequestParam(required = false) Classe classe,
            @RequestParam(required = false) Origem.Tipo origem,
            @RequestParam(required = false) RiscoExtincao risco,
            @RequestParam(required = false) String busca,
            @RequestParam(defaultValue = "0") @Min(0) int pagina,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int tamanho) {
        return service.listar(new FiltroAnimal(classe, origem, risco, busca), pagina, tamanho);
    }

    @GetMapping("/{id}")
    public AnimalResposta buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping
    public ResponseEntity<AnimalResposta> cadastrar(@Valid @RequestBody DadosAnimal dados) {
        AnimalResposta criado = service.cadastrar(dados);
        return ResponseEntity.created(URI.create("/animais/" + criado.id())).body(criado);
    }

    @PutMapping("/{id}")
    public AnimalResposta atualizar(@PathVariable Long id, @Valid @RequestBody DadosAnimal dados) {
        return service.atualizar(id, dados);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable Long id) {
        service.remover(id);
    }
}
