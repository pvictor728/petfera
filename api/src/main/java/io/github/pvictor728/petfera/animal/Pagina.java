package io.github.pvictor728.petfera.animal;

import java.util.List;
import org.springframework.data.domain.Page;

public record Pagina<T>(List<T> itens, int pagina, int totalPaginas, long totalItens) {

    static <T> Pagina<T> de(Page<T> page) {
        return new Pagina<>(page.getContent(), page.getNumber(), page.getTotalPages(), page.getTotalElements());
    }
}
