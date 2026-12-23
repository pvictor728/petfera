package io.github.pvictor728.petfera.demo;

import io.github.pvictor728.petfera.animal.AnimalService;
import io.github.pvictor728.petfera.animal.Caracteristicas;
import io.github.pvictor728.petfera.animal.Caracteristicas.DeAnfibio;
import io.github.pvictor728.petfera.animal.Caracteristicas.DeAve;
import io.github.pvictor728.petfera.animal.Caracteristicas.DeMamifero;
import io.github.pvictor728.petfera.animal.Caracteristicas.DeReptil;
import io.github.pvictor728.petfera.animal.DadosAnimal;
import io.github.pvictor728.petfera.animal.Nutricao;
import io.github.pvictor728.petfera.animal.Origem;
import io.github.pvictor728.petfera.animal.RiscoExtincao;
import io.github.pvictor728.petfera.animal.Sexo;
import io.github.pvictor728.petfera.equipe.DadosTratador;
import io.github.pvictor728.petfera.equipe.DadosVeterinario;
import io.github.pvictor728.petfera.equipe.NivelSeguranca;
import io.github.pvictor728.petfera.equipe.TratadorService;
import io.github.pvictor728.petfera.equipe.VeterinarioService;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Espécies reais, com a categoria mundial da IUCN. Os animais e a equipe são fictícios. */
@Component
@ConditionalOnProperty(name = "DEMO", havingValue = "true")
public class DadosDeExemplo implements ApplicationRunner {

    private final AnimalService animais;
    private final VeterinarioService veterinarios;
    private final TratadorService tratadores;

    public DadosDeExemplo(AnimalService animais, VeterinarioService veterinarios, TratadorService tratadores) {
        this.animais = animais;
        this.veterinarios = veterinarios;
        this.tratadores = tratadores;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        // Todo animal tem equipe: sem equipe, o banco está vazio.
        if (!veterinarios.listar().isEmpty() || !tratadores.listar().isEmpty()) {
            return;
        }
        Long lia = veterinarios.cadastrar(new DadosVeterinario("Lia Montenegro", "CRMV-RN 900001")).id();
        Long caio = veterinarios.cadastrar(new DadosVeterinario("Caio Bandeira", "CRMV-RN 900002")).id();
        Long verde = tratador("Nina Vilar", NivelSeguranca.VERDE);
        Long azul = tratador("Davi Moura", NivelSeguranca.AZUL);
        Long vermelhoA = tratador("Rute Sales", NivelSeguranca.VERMELHO);
        Long vermelhoB = tratador("Igor Pontes", NivelSeguranca.VERMELHO);

        animal("Xoxo", "Axolote", "Ambystoma mexicanum", Sexo.INDEFINIDO, Nutricao.CARNIVORO, RiscoExtincao.CR, false,
                Origem.exotico("Vale do México"),
                new DeAnfibio("16 a 18 °C", "Vive na água", "Solta a pele aos pedaços", "Brânquias, pulmões e pele"),
                lia, verde);
        animal("Cururu", "Sapo-cururu", "Rhinella diptycha", Sexo.MACHO, Nutricao.INSETIVORO, RiscoExtincao.LC, false,
                Origem.nativo(true, true),
                new DeAnfibio("22 a 28 °C", "60 a 80%", "Come a pele que solta", "Pulmões e pele"),
                lia, verde);
        animal("Folha", "Perereca-macaco", "Phyllomedusa bicolor", Sexo.FEMEA, Nutricao.INSETIVORO, RiscoExtincao.LC, false,
                Origem.nativo(true, false),
                new DeAnfibio("24 a 28 °C", "70 a 90%", "Come a pele que solta", "Pulmões e pele"),
                lia, verde);
        animal("Ouro", "Rã-dourada-venenosa", "Phyllobates terribilis", Sexo.MACHO, Nutricao.INSETIVORO, RiscoExtincao.EN, true,
                Origem.exotico("Costa do Pacífico da Colômbia"),
                new DeAnfibio("22 a 26 °C", "80 a 100%", "Come a pele que solta", "Pulmões e pele"),
                lia, vermelhoA);
        animal("Bento", "Calopsita", "Nymphicus hollandicus", Sexo.MACHO, Nutricao.HERBIVORO, RiscoExtincao.LC, false,
                Origem.domestico(false),
                new DeAve(true, "Cinza e amarelo", "Cacatua"),
                lia, verde);
        animal("Anil", "Arara-azul-grande", "Anodorhynchus hyacinthinus", Sexo.FEMEA, Nutricao.HERBIVORO, RiscoExtincao.VU, false,
                Origem.nativo(true, true),
                new DeAve(true, "Azul", "Psitacídeo"),
                lia, verde);
        animal("Loro", "Papagaio-verdadeiro", "Amazona aestiva", Sexo.MACHO, Nutricao.HERBIVORO, RiscoExtincao.NT, false,
                Origem.nativo(true, true),
                new DeAve(true, "Verde, com amarelo e azul na cabeça", "Psitacídeo"),
                lia, azul);
        animal("Grafite", "Papagaio-cinzento", "Psittacus erithacus", Sexo.FEMEA, Nutricao.HERBIVORO, RiscoExtincao.EN, false,
                Origem.exotico("África Ocidental e Central"),
                new DeAve(true, "Cinza, de cauda vermelha", "Psitacídeo"),
                lia, verde);
        animal("Pandora", "Onça-pintada", "Panthera onca", Sexo.FEMEA, Nutricao.CARNIVORO, RiscoExtincao.NT, true,
                Origem.nativo(true, false),
                new DeMamifero("Curta, amarela com rosetas pretas", "Anda, escala e nada"),
                caio, vermelhoA);
        animal("Mingau", "Gato", "Felis catus", Sexo.MACHO, Nutricao.CARNIVORO, RiscoExtincao.NE, false,
                Origem.domestico(true),
                new DeMamifero("Longa e cinza", "Anda e salta"),
                caio, azul);
        animal("Brasa", "Mico-leão-dourado", "Leontopithecus rosalia", Sexo.FEMEA, Nutricao.ONIVORO, RiscoExtincao.EN, false,
                Origem.nativo(true, true),
                new DeMamifero("Longa e dourada", "Salta entre os galhos"),
                caio, azul);
        animal("Sentinela", "Suricato", "Suricata suricatta", Sexo.MACHO, Nutricao.INSETIVORO, RiscoExtincao.LC, false,
                Origem.exotico("Sul da África"),
                new DeMamifero("Curta, parda com listras", "Anda e escava"),
                caio, azul);
        animal("Titã", "Teiú", "Salvator merianae", Sexo.MACHO, Nutricao.ONIVORO, RiscoExtincao.LC, false,
                Origem.nativo(true, true),
                new DeReptil("Caminha e corre", "Aos pedaços, várias vezes por ano"),
                caio, azul);
        animal("Cipó", "Jiboia", "Boa constrictor", Sexo.FEMEA, Nutricao.CARNIVORO, RiscoExtincao.LC, false,
                Origem.nativo(true, true),
                new DeReptil("Rasteja", "Inteira, a cada poucos meses"),
                caio, vermelhoB);
        animal("Brejo", "Jacaré-de-papo-amarelo", "Caiman latirostris", Sexo.MACHO, Nutricao.CARNIVORO, RiscoExtincao.LC, true,
                Origem.nativo(true, false),
                new DeReptil("Nada e caminha", "Aos pedaços, o ano todo"),
                caio, vermelhoB);
        animal("Duna", "Dragão-barbudo", "Pogona vitticeps", Sexo.FEMEA, Nutricao.ONIVORO, RiscoExtincao.LC, false,
                Origem.exotico("Interior da Austrália"),
                new DeReptil("Caminha e escala", "Aos pedaços, a cada poucos meses"),
                caio, azul);
    }

    private Long tratador(String nome, NivelSeguranca nivel) {
        return tratadores.cadastrar(new DadosTratador(nome, nivel)).id();
    }

    private void animal(
            String nome, String especie, String nomeCientifico, Sexo sexo, Nutricao nutricao, RiscoExtincao risco,
            boolean perigoso, Origem origem, Caracteristicas caracteristicas, Long veterinario, Long tratador) {
        animais.cadastrar(new DadosAnimal(nome, especie, nomeCientifico, sexo, nutricao, risco, perigoso, origem,
                caracteristicas, veterinario, tratador));
    }
}
