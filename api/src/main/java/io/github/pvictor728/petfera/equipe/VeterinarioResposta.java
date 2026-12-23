package io.github.pvictor728.petfera.equipe;

public record VeterinarioResposta(Long id, String nome, String crmv) {

    public static VeterinarioResposta de(Veterinario veterinario) {
        return new VeterinarioResposta(veterinario.getId(), veterinario.getNome(), veterinario.getCrmv());
    }
}
