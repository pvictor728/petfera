package io.github.pvictor728.petfera.animal;

import io.github.pvictor728.petfera.equipe.Tratador;
import io.github.pvictor728.petfera.equipe.Veterinario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

// O EntityGraph carrega a equipe junto para evitar N+1.
public interface AnimalRepository extends JpaRepository<Animal, Long>, JpaSpecificationExecutor<Animal> {

    @Override
    @EntityGraph(attributePaths = {"veterinario", "tratador"})
    Page<Animal> findAll(Specification<Animal> filtro, Pageable pagina);

    @Override
    @EntityGraph(attributePaths = {"veterinario", "tratador"})
    Optional<Animal> findById(Long id);

    @EntityGraph(attributePaths = {"veterinario", "tratador"})
    List<Animal> findByVeterinarioOrderByNome(Veterinario veterinario);

    @EntityGraph(attributePaths = {"veterinario", "tratador"})
    List<Animal> findByTratadorOrderByNome(Tratador tratador);

    long countByVeterinario(Veterinario veterinario);

    long countByTratador(Tratador tratador);
}
