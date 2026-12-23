package io.github.pvictor728.petfera.equipe;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class NivelSegurancaTest {

    @ParameterizedTest
    @CsvSource({
        "VERDE, VERDE, true", "VERDE, AZUL, false", "VERDE, VERMELHO, false",
        "AZUL, VERDE, true", "AZUL, AZUL, true", "AZUL, VERMELHO, false",
        "VERMELHO, VERDE, true", "VERMELHO, AZUL, true", "VERMELHO, VERMELHO, true"
    })
    void nivelMaiorAtendeOsMenores(NivelSeguranca nivel, NivelSeguranca minimo, boolean atende) {
        assertEquals(atende, nivel.atende(minimo));
    }
}
