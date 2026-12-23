package io.github.pvictor728.petfera.equipe;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TratadorRepository extends JpaRepository<Tratador, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM Tratador t WHERE t.id = :id")
    Optional<Tratador> buscarComTrava(@Param("id") Long id);
}
