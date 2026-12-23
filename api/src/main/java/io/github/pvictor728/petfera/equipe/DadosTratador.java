package io.github.pvictor728.petfera.equipe;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DadosTratador(@NotBlank @Size(max = 120) String nome, @NotNull NivelSeguranca nivel) {
}
