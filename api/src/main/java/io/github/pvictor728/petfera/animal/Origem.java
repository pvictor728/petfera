package io.github.pvictor728.petfera.animal;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Cada tipo preenche só os próprios campos. */
@Embeddable
@JsonInclude(JsonInclude.Include.NON_NULL)
public record Origem(
        @NotNull @Enumerated(EnumType.STRING) @Column(name = "origem") Tipo tipo,
        Boolean pedigree,
        @Size(max = 80) String regiao,
        Boolean permissaoIbama,
        Boolean licencaTransporte) {

    public enum Tipo {
        DOMESTICO,
        EXOTICO,
        NATIVO
    }

    public static Origem domestico(boolean pedigree) {
        return new Origem(Tipo.DOMESTICO, pedigree, null, null, null);
    }

    public static Origem exotico(String regiao) {
        return new Origem(Tipo.EXOTICO, null, regiao, null, null);
    }

    public static Origem nativo(boolean permissaoIbama, boolean licencaTransporte) {
        return new Origem(Tipo.NATIVO, null, null, permissaoIbama, licencaTransporte);
    }

    @JsonIgnore
    @AssertTrue(message = "informe só pedigree (DOMESTICO), só regiao (EXOTICO) "
            + "ou permissaoIbama e licencaTransporte (NATIVO)")
    public boolean isCompleta() {
        boolean temPedigree = pedigree != null;
        boolean temRegiao = regiao != null && !regiao.isBlank();
        boolean semDadosDeNativo = permissaoIbama == null && licencaTransporte == null;
        return switch (tipo) {
            case DOMESTICO -> temPedigree && regiao == null && semDadosDeNativo;
            case EXOTICO -> temRegiao && !temPedigree && semDadosDeNativo;
            case NATIVO -> permissaoIbama != null && licencaTransporte != null && !temPedigree && regiao == null;
            case null -> true;
        };
    }
}
