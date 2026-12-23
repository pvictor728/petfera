package io.github.pvictor728.petfera;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

@ApiTest
class MigracaoTest {

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    Flyway flyway;

    @BeforeEach
    void prepararBanco() {
        jdbc.execute("TRUNCATE animal, veterinario, tratador RESTART IDENTITY");
        jdbc.execute("INSERT INTO veterinario (nome, crmv) VALUES ('Lia', 'CRMV-RN 1')");
        jdbc.execute("INSERT INTO tratador (nome, nivel) VALUES ('Rute', 'VERMELHO')");
    }

    @Test
    void aplicaTodasAsMigracoes() {
        assertTrue(flyway.validateWithResult().validationSuccessful);
        assertEquals(0, flyway.info().pending().length);
        assertEquals(0, flyway.migrate().migrationsExecuted);
    }

    // O banco repete as regras da API para o caso de outro programa escrever nele.
    @ParameterizedTest
    @CsvSource(delimiter = '|', quoteCharacter = '"', value = {
        "MAMIFERO | DOMESTICO | pelagem, deslocamento, pedigree       | 'x', 'x', TRUE       | true",
        "MAMIFERO | NATIVO    | pelagem, deslocamento, permissao_ibama, licenca_transporte | 'x', 'x', TRUE, FALSE | true",
        "MAMIFERO | NATIVO    | pelagem, deslocamento, permissao_ibama, licenca_transporte | 'x', 'x', FALSE, TRUE | false",
        "MAMIFERO | NATIVO    | pelagem, deslocamento, licenca_transporte | 'x', 'x', TRUE   | false",
        "MAMIFERO | EXOTICO   | pelagem, deslocamento                 | 'x', 'x'             | false",
        "MAMIFERO | EXOTICO   | pelagem, deslocamento, regiao, pedigree | 'x', 'x', 'x', TRUE | false",
        "MAMIFERO | DOMESTICO | pelagem, pedigree                     | 'x', TRUE            | false",
        "MAMIFERO | DOMESTICO | pelagem, deslocamento, pedigree, voa  | 'x', 'x', TRUE, TRUE | false",
        "AVE      | DOMESTICO | voa, cor, tipo, pedigree              | TRUE, 'x', 'x', TRUE | true",
        "REPTIL   | DOMESTICO | locomocao, periodo_muda, pedigree     | 'x', 'x', TRUE       | true",
        "ANFIBIO  | DOMESTICO | temperatura, umidade, muda, respiracao, pedigree | 'x', 'x', 'x', 'x', TRUE | true",
        "PEIXE    | DOMESTICO | pedigree                              | TRUE                 | false"
    })
    void bancoSoAceitaAnimalCoerente(
            String classe, String origem, String colunas, String valores, boolean aceita) {
        String sql = """
                INSERT INTO animal (classe, origem, nome, especie, nome_cientifico, sexo, nutricao, risco_extincao,
                    perigoso, veterinario_id, tratador_id, %s)
                VALUES ('%s', '%s', 'x', 'x', 'x', 'MACHO', 'ONIVORO', 'LC', FALSE, 1, 1, %s)
                """.formatted(colunas, classe, origem, valores);
        if (aceita) {
            assertEquals(1, jdbc.update(sql));
        } else {
            assertThrows(DataIntegrityViolationException.class, () -> jdbc.update(sql));
        }
    }
}
