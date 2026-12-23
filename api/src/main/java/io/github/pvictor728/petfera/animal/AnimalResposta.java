package io.github.pvictor728.petfera.animal;

import io.github.pvictor728.petfera.equipe.NivelSeguranca;
import io.github.pvictor728.petfera.equipe.TratadorResposta;
import io.github.pvictor728.petfera.equipe.VeterinarioResposta;

public record AnimalResposta(
        Long id,
        String nome,
        String especie,
        String nomeCientifico,
        Sexo sexo,
        Nutricao nutricao,
        RiscoExtincao riscoExtincao,
        boolean perigoso,
        NivelSeguranca nivelMinimo,
        Origem origem,
        Caracteristicas caracteristicas,
        VeterinarioResposta veterinario,
        TratadorResposta tratador) {

    static AnimalResposta de(Animal animal) {
        return new AnimalResposta(
                animal.getId(),
                animal.getNome(),
                animal.getEspecie(),
                animal.getNomeCientifico(),
                animal.getSexo(),
                animal.getNutricao(),
                animal.getRiscoExtincao(),
                animal.isPerigoso(),
                animal.nivelMinimo(),
                animal.getOrigem(),
                animal.getCaracteristicas(),
                VeterinarioResposta.de(animal.getVeterinario()),
                TratadorResposta.de(animal.getTratador()));
    }
}
