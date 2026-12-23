package io.github.pvictor728.petfera.animal;

import io.github.pvictor728.petfera.equipe.NivelSeguranca;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("REPTIL")
public class Reptil extends Animal {

    private String locomocao;
    private String periodoMuda;

    protected Reptil() {
        // exigido pelo JPA
    }

    @Override
    protected NivelSeguranca nivelDaClasse() {
        return NivelSeguranca.AZUL;
    }

    @Override
    protected Caracteristicas getCaracteristicas() {
        return new Caracteristicas.DeReptil(locomocao, periodoMuda);
    }

    @Override
    protected void setCaracteristicas(Caracteristicas caracteristicas) {
        if (!(caracteristicas instanceof Caracteristicas.DeReptil dados)) {
            throw classeDiferente();
        }
        locomocao = dados.locomocao();
        periodoMuda = dados.periodoMuda();
    }
}
