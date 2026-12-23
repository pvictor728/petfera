package io.github.pvictor728.petfera.animal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.github.pvictor728.petfera.ApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@ApiTest
class AnimalApiTest {

    static final String ANFIBIO = """
            {"classe": "ANFIBIO", "temperatura": "22 a 28 °C", "umidade": "70%", "muda": "Come a pele",
             "respiracao": "Pulmões e pele"}""";
    static final String AVE = """
            {"classe": "AVE", "voa": true, "cor": "Azul", "tipo": "Psitacídeo"}""";
    static final String MAMIFERO = """
            {"classe": "MAMIFERO", "pelagem": "Curta", "deslocamento": "Anda"}""";
    static final String REPTIL = """
            {"classe": "REPTIL", "locomocao": "Rasteja", "periodoMuda": "A cada dois meses"}""";
    static final String DOMESTICO = """
            {"tipo": "DOMESTICO", "pedigree": false}""";
    static final String EXOTICO = """
            {"tipo": "EXOTICO", "regiao": "Austrália"}""";
    static final String NATIVO = """
            {"tipo": "NATIVO", "permissaoIbama": true, "licencaTransporte": false}""";

    static String animal(String nome, String caracteristicas, String origem, boolean perigoso, long tratador) {
        return """
                {"nome": "%s", "especie": "Espécie", "nomeCientifico": "Genus species", "sexo": "FEMEA",
                 "nutricao": "ONIVORO", "riscoExtincao": "LC", "perigoso": %s, "origem": %s,
                 "caracteristicas": %s, "veterinarioId": 1, "tratadorId": %d}
                """.formatted(nome, perigoso, origem, caracteristicas, tratador);
    }

    static String daClasse(String classe) {
        return switch (classe) {
            case "ANFIBIO" -> ANFIBIO;
            case "AVE" -> AVE;
            case "MAMIFERO" -> MAMIFERO;
            default -> REPTIL;
        };
    }

    ResultActions criar(String corpo) throws Exception {
        return mvc.perform(post("/animais").contentType(MediaType.APPLICATION_JSON).content(corpo));
    }

    ResultActions editar(long id, String corpo) throws Exception {
        return mvc.perform(put("/animais/" + id).contentType(MediaType.APPLICATION_JSON).content(corpo));
    }

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcTemplate jdbc;

    @BeforeEach
    void prepararBanco() {
        jdbc.execute("TRUNCATE animal, veterinario, tratador RESTART IDENTITY");
        jdbc.execute("INSERT INTO veterinario (nome, crmv) VALUES ('Lia', 'CRMV-RN 1')");
        jdbc.execute("INSERT INTO tratador (nome, nivel) VALUES "
                + "('Nina', 'VERDE'), ('Davi', 'AZUL'), ('Rute', 'VERMELHO')");
    }

    @ParameterizedTest
    @ValueSource(strings = {"ANFIBIO", "AVE", "MAMIFERO", "REPTIL"})
    void cadastraEDevolveCadaClasse(String classe) throws Exception {
        criar(animal("Anil", daClasse(classe), NATIVO, false, 3))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/animais/1"));

        mvc.perform(get("/animais/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Anil"))
                .andExpect(jsonPath("$.caracteristicas.classe").value(classe))
                .andExpect(jsonPath("$.origem.tipo").value("NATIVO"))
                .andExpect(jsonPath("$.origem.licencaTransporte").value(false))
                .andExpect(jsonPath("$.origem.pedigree").doesNotExist())
                .andExpect(jsonPath("$.origem.completa").doesNotExist())
                .andExpect(jsonPath("$.veterinario.nome").value("Lia"))
                .andExpect(jsonPath("$.tratador.nivel").value("VERMELHO"));
    }

    // Tratadores: 1 verde, 2 azul, 3 vermelho.
    @ParameterizedTest
    @CsvSource({
        "ANFIBIO, false, 1, 201", "AVE, false, 1, 201", "ANFIBIO, false, 3, 201", "AVE, false, 2, 201",
        "MAMIFERO, false, 1, 422", "MAMIFERO, false, 2, 201", "MAMIFERO, false, 3, 201",
        "REPTIL, false, 1, 422", "REPTIL, false, 2, 201", "REPTIL, false, 3, 201",
        "ANFIBIO, true, 2, 422", "AVE, true, 1, 422", "MAMIFERO, true, 2, 422", "REPTIL, true, 2, 422",
        "ANFIBIO, true, 3, 201", "REPTIL, true, 3, 201"
    })
    void exigeNivelMinimoDoTratador(String classe, boolean perigoso, long tratador, int resposta) throws Exception {
        criar(animal("Anil", daClasse(classe), EXOTICO, perigoso, tratador)).andExpect(status().is(resposta));
    }

    @Test
    void explicaPorQueOTratadorNaoServe() throws Exception {
        criar(animal("Pandora", MAMIFERO, NATIVO, true, 2))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.title").value("Regra não atendida"))
                .andExpect(jsonPath("$.detail").value(
                        "Pandora exige tratador de nível VERMELHO ou maior, e Davi tem nível AZUL"));
    }

    @Test
    void nativoPrecisaDePermissaoDoIbama() throws Exception {
        String semPermissao = NATIVO.replace("\"permissaoIbama\": true", "\"permissaoIbama\": false");

        criar(animal("Anil", AVE, semPermissao, false, 1))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("Animal nativo precisa de permissão do Ibama"));

        criar(animal("Anil", AVE, NATIVO, false, 1)).andExpect(status().isCreated());
        editar(1, animal("Anil", AVE, semPermissao, false, 1)).andExpect(status().isUnprocessableContent());
    }

    @Test
    void aplicaONivelAoEditarEAoTrocarOTratador() throws Exception {
        criar(animal("Cipó", REPTIL, EXOTICO, false, 2)).andExpect(status().isCreated());

        editar(1, animal("Cipó", REPTIL, EXOTICO, true, 2)).andExpect(status().isUnprocessableContent());
        editar(1, animal("Cipó", REPTIL, EXOTICO, false, 1)).andExpect(status().isUnprocessableContent());
        mvc.perform(get("/animais/1"))
                .andExpect(jsonPath("$.perigoso").value(false))
                .andExpect(jsonPath("$.tratador.id").value(2));

        editar(1, animal("Cipó", REPTIL, DOMESTICO, true, 3)).andExpect(status().isOk());
        mvc.perform(get("/animais/1"))
                .andExpect(jsonPath("$.nivelMinimo").value("VERMELHO"))
                .andExpect(jsonPath("$.origem.tipo").value("DOMESTICO"))
                .andExpect(jsonPath("$.origem.regiao").doesNotExist());
    }

    @Test
    void naoMudaAClasse() throws Exception {
        criar(animal("Anil", AVE, EXOTICO, false, 3)).andExpect(status().isCreated());
        editar(1, animal("Anil", REPTIL, EXOTICO, false, 3)).andExpect(status().isUnprocessableContent());
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "{\"tipo\": \"DOMESTICO\"}",
        "{\"tipo\": \"DOMESTICO\", \"pedigree\": true, \"regiao\": \"Ásia\"}",
        "{\"tipo\": \"EXOTICO\", \"regiao\": \" \"}",
        "{\"tipo\": \"NATIVO\", \"permissaoIbama\": true}"
    })
    void recusaOrigemComCamposDeOutroTipo(String origem) throws Exception {
        criar(animal("Anil", AVE, origem, false, 1))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos['origem.completa']").exists());
    }

    @Test
    void recusaDadosInvalidosEmPortugues() throws Exception {
        criar("""
                {"nome": " ", "caracteristicas": {"classe": "AVE", "voa": true, "cor": ""}}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Pedido inválido"))
                .andExpect(jsonPath("$.campos.nome").value("não deve estar em branco"))
                .andExpect(jsonPath("$.campos.origem").exists())
                .andExpect(jsonPath("$.campos.veterinarioId").exists())
                .andExpect(jsonPath("$.campos['caracteristicas.cor']").exists());

        criar(animal("Anil", AVE.replace("AVE", "PEIXE"), EXOTICO, false, 1))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(
                        "Informe caracteristicas.classe: ANFIBIO, AVE, MAMIFERO ou REPTIL"));
        criar(animal("Anil", AVE, EXOTICO, false, 1).replace("ONIVORO", "FRUTAS"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(
                        "Valor inválido: FRUTAS. Use um destes: [CARNIVORO, HERBIVORO, INSETIVORO, ONIVORO]"));
        criar("{").andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").value("JSON inválido"));
    }

    @Test
    void recusaEquipeInexistente() throws Exception {
        criar(animal("Anil", AVE, EXOTICO, false, 99))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Tratador 99 não encontrado"));
        criar(animal("Anil", AVE, EXOTICO, false, 1).replace("\"veterinarioId\": 1", "\"veterinarioId\": 99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void filtraEBusca() throws Exception {
        criar(animal("Anil", AVE, NATIVO, false, 3)).andExpect(status().isCreated());
        criar(animal("Bento", AVE, DOMESTICO, false, 3)).andExpect(status().isCreated());
        criar(animal("Cipó", REPTIL, NATIVO, false, 3).replace("LC", "VU")).andExpect(status().isCreated());
        criar(animal("Duna 100%", REPTIL, EXOTICO, false, 3).replace("Genus species", "Pogona vitticeps"))
                .andExpect(status().isCreated());

        conta(4);
        conta(2, "classe", "AVE");
        conta(2, "origem", "NATIVO");
        conta(1, "risco", "VU");
        conta(1, "classe", "AVE", "origem", "NATIVO");
        conta(1, "busca", "CIPÓ");
        conta(1, "busca", "pogona");
        conta(4, "busca", "espéc");
        conta(1, "busca", "%");
        conta(0, "busca", "_");
        conta(0, "busca", "\\");
        conta(0, "classe", "MAMIFERO");
    }

    private void conta(int total, String... filtros) throws Exception {
        var pedido = get("/animais");
        for (int i = 0; i < filtros.length; i += 2) {
            pedido.param(filtros[i], filtros[i + 1]);
        }
        mvc.perform(pedido).andExpect(status().isOk()).andExpect(jsonPath("$.totalItens").value(total));
    }

    @Test
    void pagina() throws Exception {
        for (String nome : new String[] {"C", "A", "B"}) {
            criar(animal(nome, AVE, EXOTICO, false, 1)).andExpect(status().isCreated());
        }

        mvc.perform(get("/animais?tamanho=2&pagina=1"))
                .andExpect(jsonPath("$.itens.length()").value(1))
                .andExpect(jsonPath("$.itens[0].nome").value("C"))
                .andExpect(jsonPath("$.pagina").value(1))
                .andExpect(jsonPath("$.totalPaginas").value(2));
        mvc.perform(get("/animais?tamanho=101&pagina=-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.tamanho").exists())
                .andExpect(jsonPath("$.campos.pagina").exists());
        mvc.perform(get("/animais?classe=PEIXE"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(
                        "classe: Valor inválido: PEIXE. Use um destes: [ANFIBIO, AVE, MAMIFERO, REPTIL]"));
    }

    @Test
    void remove() throws Exception {
        criar(animal("Anil", AVE, EXOTICO, false, 1)).andExpect(status().isCreated());

        mvc.perform(delete("/animais/1")).andExpect(status().isNoContent());
        mvc.perform(get("/animais/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Não encontrado"));
        mvc.perform(delete("/animais/1")).andExpect(status().isNotFound());
        editar(1, animal("Anil", AVE, EXOTICO, false, 1)).andExpect(status().isNotFound());
    }

    @Test
    void respondeEmPortuguesForaDasRotas() throws Exception {
        mvc.perform(get("/nada"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Rota não encontrada"));
        mvc.perform(delete("/animais"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.detail").value("Método DELETE não aceito nesta rota"));
        mvc.perform(post("/animais").contentType(MediaType.TEXT_PLAIN).content("oi"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.detail").value("Envie o corpo em JSON"));
    }
}
