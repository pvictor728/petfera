package io.github.pvictor728.petfera.equipe;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record DadosVeterinario(
        @NotBlank @Size(max = 120) String nome,
        @NotBlank @Pattern(regexp = "CRMV-[A-Z]{2} \\d{1,6}", message = "use o formato CRMV-RN 1234") String crmv) {
}
