package io.github.pvictor728.petfera.animal;

import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.data.jpa.domain.Specification;

/** Campos nulos não filtram. */
public record FiltroAnimal(Classe classe, Origem.Tipo origem, RiscoExtincao risco, String busca) {

    Specification<Animal> comoConsulta() {
        return (animal, consulta, cb) -> {
            List<Predicate> condicoes = new ArrayList<>();
            if (classe != null) {
                condicoes.add(cb.equal(animal.get("classe"), classe));
            }
            if (origem != null) {
                condicoes.add(cb.equal(animal.get("origem").get("tipo"), origem));
            }
            if (risco != null) {
                condicoes.add(cb.equal(animal.get("riscoExtincao"), risco));
            }
            if (busca != null && !busca.isBlank()) {
                // Sem isso, % e _ valeriam por qualquer texto.
                String texto = busca.strip().toLowerCase(Locale.ROOT).replaceAll("([\\\\%_])", "\\\\$1");
                condicoes.add(cb.or(
                        cb.like(cb.lower(animal.get("nome")), "%" + texto + "%", '\\'),
                        cb.like(cb.lower(animal.get("especie")), "%" + texto + "%", '\\'),
                        cb.like(cb.lower(animal.get("nomeCientifico")), "%" + texto + "%", '\\')));
            }
            return cb.and(condicoes.toArray(Predicate[]::new));
        };
    }
}
