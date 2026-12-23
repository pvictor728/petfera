package io.github.pvictor728.petfera.equipe;

/** Do menor para o maior. A ordem é usada na comparação. */
public enum NivelSeguranca {
    VERDE,
    AZUL,
    VERMELHO;

    public boolean atende(NivelSeguranca minimo) {
        return compareTo(minimo) >= 0;
    }
}
