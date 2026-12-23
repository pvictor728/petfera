package io.github.pvictor728.petfera.animal;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Dados que só existem em uma das classes. No JSON, o campo "classe" diz qual é. */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "classe")
@JsonSubTypes({
    @JsonSubTypes.Type(value = Caracteristicas.DeAnfibio.class, name = "ANFIBIO"),
    @JsonSubTypes.Type(value = Caracteristicas.DeAve.class, name = "AVE"),
    @JsonSubTypes.Type(value = Caracteristicas.DeMamifero.class, name = "MAMIFERO"),
    @JsonSubTypes.Type(value = Caracteristicas.DeReptil.class, name = "REPTIL")
})
public sealed interface Caracteristicas {

    record DeAnfibio(
            @NotBlank @Size(max = 60) String temperatura,
            @NotBlank @Size(max = 60) String umidade,
            @NotBlank @Size(max = 60) String muda,
            @NotBlank @Size(max = 60) String respiracao) implements Caracteristicas {
    }

    record DeAve(
            @NotNull Boolean voa,
            @NotBlank @Size(max = 60) String cor,
            @NotBlank @Size(max = 60) String tipo) implements Caracteristicas {
    }

    record DeMamifero(
            @NotBlank @Size(max = 60) String pelagem,
            @NotBlank @Size(max = 60) String deslocamento) implements Caracteristicas {
    }

    record DeReptil(
            @NotBlank @Size(max = 60) String locomocao,
            @NotBlank @Size(max = 60) String periodoMuda) implements Caracteristicas {
    }
}
