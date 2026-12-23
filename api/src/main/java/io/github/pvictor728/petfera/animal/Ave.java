package io.github.pvictor728.petfera.animal;

import io.github.pvictor728.petfera.equipe.NivelSeguranca;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("AVE")
public class Ave extends Animal {

    private Boolean voa;
    private String cor;
    private String tipo;

    protected Ave() {
        // exigido pelo JPA
    }

    @Override
    protected NivelSeguranca nivelDaClasse() {
        return NivelSeguranca.VERDE;
    }

    @Override
    protected Caracteristicas getCaracteristicas() {
        return new Caracteristicas.DeAve(voa, cor, tipo);
    }

    @Override
    protected void setCaracteristicas(Caracteristicas caracteristicas) {
        if (!(caracteristicas instanceof Caracteristicas.DeAve dados)) {
            throw classeDiferente();
        }
        voa = dados.voa();
        cor = dados.cor();
        tipo = dados.tipo();
    }
}
