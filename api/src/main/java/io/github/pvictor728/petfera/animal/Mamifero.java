package io.github.pvictor728.petfera.animal;

import io.github.pvictor728.petfera.equipe.NivelSeguranca;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("MAMIFERO")
public class Mamifero extends Animal {

    private String pelagem;
    private String deslocamento;

    protected Mamifero() {
        // exigido pelo JPA
    }

    @Override
    protected NivelSeguranca nivelDaClasse() {
        return NivelSeguranca.AZUL;
    }

    @Override
    protected Caracteristicas getCaracteristicas() {
        return new Caracteristicas.DeMamifero(pelagem, deslocamento);
    }

    @Override
    protected void setCaracteristicas(Caracteristicas caracteristicas) {
        if (!(caracteristicas instanceof Caracteristicas.DeMamifero dados)) {
            throw classeDiferente();
        }
        pelagem = dados.pelagem();
        deslocamento = dados.deslocamento();
    }
}
