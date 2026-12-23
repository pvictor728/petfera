package io.github.pvictor728.petfera.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.github.pvictor728.petfera.ApiTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@ApiTest
@TestPropertySource(properties = "DEMO=true")
class DadosDeExemploTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    DadosDeExemplo dadosDeExemplo;

    @Test
    void preencheSoBancoVazio() throws Exception {
        dadosDeExemplo.run(null);

        mvc.perform(get("/animais")).andExpect(jsonPath("$.totalItens").value(16));
        for (String classe : new String[] {"ANFIBIO", "AVE", "MAMIFERO", "REPTIL"}) {
            mvc.perform(get("/animais").param("classe", classe)).andExpect(jsonPath("$.totalItens").value(4));
        }
        for (String origem : new String[] {"DOMESTICO", "EXOTICO", "NATIVO"}) {
            mvc.perform(get("/animais").param("origem", origem))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.itens[0]").exists());
        }
        assertEquals(16, jdbc.queryForObject("SELECT count(DISTINCT nome_cientifico) FROM animal", Integer.class));

        jdbc.execute("DELETE FROM animal");
        dadosDeExemplo.run(null);
        mvc.perform(get("/animais")).andExpect(jsonPath("$.totalItens").value(0));
    }
}
