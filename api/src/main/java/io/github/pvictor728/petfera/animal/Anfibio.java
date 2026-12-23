package io.github.pvictor728.petfera.animal;

import io.github.pvictor728.petfera.equipe.NivelSeguranca;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("ANFIBIO")
public class Anfibio extends Animal {

    private String temperatura;
    private String umidade;
    private String muda;
    private String respiracao;

    protected Anfibio() {
        // exigido pelo JPA
    }

    @Override
    protected NivelSeguranca nivelDaClasse() {
        return NivelSeguranca.VERDE;
    }

    @Override
    protected Caracteristicas getCaracteristicas() {
        return new Caracteristicas.DeAnfibio(temperatura, umidade, muda, respiracao);
    }

    @Override
    protected void setCaracteristicas(Caracteristicas caracteristicas) {
        if (!(caracteristicas instanceof Caracteristicas.DeAnfibio dados)) {
            throw classeDiferente();
        }
        temperatura = dados.temperatura();
        umidade = dados.umidade();
        muda = dados.muda();
        respiracao = dados.respiracao();
    }
}
