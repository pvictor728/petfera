package io.github.pvictor728.petfera.animal;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DadosAnimal(
        @NotBlank @Size(max = 80) String nome,
        @NotBlank @Size(max = 80) String especie,
        @NotBlank @Size(max = 80) String nomeCientifico,
        @NotNull Sexo sexo,
        @NotNull Nutricao nutricao,
        @NotNull RiscoExtincao riscoExtincao,
        @NotNull Boolean perigoso,
        @NotNull @Valid Origem origem,
        @NotNull @Valid Caracteristicas caracteristicas,
        @NotNull Long veterinarioId,
        @NotNull Long tratadorId) {
}
