package io.github.pvictor728.petfera.equipe;

public record TratadorResposta(Long id, String nome, NivelSeguranca nivel) {

    public static TratadorResposta de(Tratador tratador) {
        return new TratadorResposta(tratador.getId(), tratador.getNome(), tratador.getNivel());
    }
}
