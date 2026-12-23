package io.github.pvictor728.petfera.equipe;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.github.pvictor728.petfera.ApiTest;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.support.TransactionTemplate;

@ApiTest
class EquipeApiTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    TransactionTemplate transacao;

    @BeforeEach
    void prepararBanco() {
        jdbc.execute("TRUNCATE animal, veterinario, tratador RESTART IDENTITY");
        jdbc.execute("INSERT INTO veterinario (nome, crmv) VALUES ('Lia', 'CRMV-RN 1')");
        jdbc.execute("INSERT INTO tratador (nome, nivel) VALUES "
                + "('Nina', 'VERDE'), ('Davi', 'AZUL'), ('Rute', 'VERMELHO')");
        jdbc.execute("""
                INSERT INTO animal (classe, nome, especie, nome_cientifico, sexo, nutricao, risco_extincao, perigoso,
                    veterinario_id, tratador_id, origem, regiao, locomocao, periodo_muda)
                VALUES ('REPTIL', 'Duna', 'Dragão-barbudo', 'Pogona vitticeps', 'FEMEA', 'ONIVORO', 'LC', FALSE,
                    1, 3, 'EXOTICO', 'Austrália', 'Caminha', 'A cada dois meses')
                """);
    }

    ResultActions enviar(String metodo, String rota, String corpo) throws Exception {
        var pedido = metodo.equals("POST") ? post(rota) : put(rota);
        return mvc.perform(pedido.contentType(MediaType.APPLICATION_JSON).content(corpo));
    }

    @Test
    void cadastraEditaERemoveVeterinario() throws Exception {
        enviar("POST", "/veterinarios", "{\"nome\": \"Caio\", \"crmv\": \"CRMV-PB 22\"}")
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/veterinarios/2"));
        enviar("PUT", "/veterinarios/2", "{\"nome\": \"Caio B.\", \"crmv\": \"CRMV-PB 22\"}")
                .andExpect(status().isOk());
        mvc.perform(get("/veterinarios"))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].nome").value("Caio B."));
        mvc.perform(delete("/veterinarios/2")).andExpect(status().isNoContent());
        mvc.perform(get("/veterinarios/2")).andExpect(status().isNotFound());
    }

    @Test
    void crmvEhUnicoETemFormato() throws Exception {
        enviar("POST", "/veterinarios", "{\"nome\": \"Caio\", \"crmv\": \"CRMV-RN 1\"}")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("CRMV-RN 1 já cadastrado"));
        enviar("POST", "/veterinarios", "{\"nome\": \"Caio\", \"crmv\": \"123\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.crmv").value("use o formato CRMV-RN 1234"));

        enviar("POST", "/veterinarios", "{\"nome\": \"Caio\", \"crmv\": \"CRMV-RN 2\"}")
                .andExpect(status().isCreated());
        enviar("PUT", "/veterinarios/2", "{\"nome\": \"Caio\", \"crmv\": \"CRMV-RN 1\"}")
                .andExpect(status().isConflict());
    }

    @Test
    void cadastraEditaERemoveTratador() throws Exception {
        enviar("POST", "/tratadores", "{\"nome\": \"Igor\", \"nivel\": \"VERDE\"}")
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/tratadores/4"));
        enviar("PUT", "/tratadores/4", "{\"nome\": \"Igor\", \"nivel\": \"AZUL\"}").andExpect(status().isOk());
        mvc.perform(get("/tratadores/4")).andExpect(jsonPath("$.nivel").value("AZUL"));
        mvc.perform(get("/tratadores")).andExpect(jsonPath("$.length()").value(4));
        mvc.perform(delete("/tratadores/4")).andExpect(status().isNoContent());
        mvc.perform(delete("/tratadores/4")).andExpect(status().isNotFound());
        enviar("POST", "/tratadores", "{\"nome\": \"\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.nome").exists())
                .andExpect(jsonPath("$.campos.nivel").exists());
    }

    @Test
    void listaOsAnimaisDeCadaUm() throws Exception {
        mvc.perform(get("/veterinarios/1/animais")).andExpect(jsonPath("$[0].nome").value("Duna"));
        mvc.perform(get("/tratadores/3/animais")).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/tratadores/1/animais"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
        mvc.perform(get("/tratadores/99/animais")).andExpect(status().isNotFound());
        mvc.perform(get("/veterinarios/99/animais")).andExpect(status().isNotFound());
    }

    @Test
    void naoRemoveQuemAindaTemAnimais() throws Exception {
        mvc.perform(delete("/veterinarios/1"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Lia ainda cuida de 1 animal"));
        mvc.perform(delete("/tratadores/3"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Rute ainda cuida de 1 animal"));
    }

    @Test
    void naoRebaixaONivelAbaixoDoQueOsAnimaisExigem() throws Exception {
        enviar("PUT", "/tratadores/3", "{\"nome\": \"Rute\", \"nivel\": \"VERDE\"}")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(
                        "O nível VERDE não permite cuidar de Duna. Troque antes o tratador."));
        mvc.perform(get("/tratadores/3")).andExpect(jsonPath("$.nivel").value("VERMELHO"));

        enviar("PUT", "/tratadores/3", "{\"nome\": \"Rute\", \"nivel\": \"AZUL\"}").andExpect(status().isOk());
    }

    @Test
    @Timeout(30)
    void cadastroDeAnimalEsperaAMudancaDeNivel() throws Exception {
        CompletableFuture<Integer> cadastro = transacao.execute(t -> {
            jdbc.update("UPDATE tratador SET nivel = 'VERDE' WHERE id = 2");
            CompletableFuture<Integer> pedido = CompletableFuture.supplyAsync(this::cadastrarReptilComDavi);
            esperarBloqueio();
            return pedido;
        });

        assertEquals(422, cadastro.get(10, TimeUnit.SECONDS));
    }

    private int cadastrarReptilComDavi() {
        try {
            return enviar("POST", "/animais", """
                    {"nome": "Cipó", "especie": "Jiboia", "nomeCientifico": "Boa constrictor", "sexo": "FEMEA",
                     "nutricao": "CARNIVORO", "riscoExtincao": "LC", "perigoso": false,
                     "origem": {"tipo": "EXOTICO", "regiao": "América"},
                     "caracteristicas": {"classe": "REPTIL", "locomocao": "Rasteja", "periodoMuda": "Bimestral"},
                     "veterinarioId": 1, "tratadorId": 2}
                    """).andReturn().getResponse().getStatus();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private void esperarBloqueio() {
        List<Integer> bloqueados;
        do {
            bloqueados = jdbc.queryForList(
                    "SELECT pid FROM pg_stat_activity WHERE cardinality(pg_blocking_pids(pid)) > 0", Integer.class);
            Thread.onSpinWait();
        } while (bloqueados.isEmpty());
    }
}
