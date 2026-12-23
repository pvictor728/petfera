package io.github.pvictor728.petfera.equipe;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Veterinario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;
    private String crmv;

    protected Veterinario() {
        // exigido pelo JPA
    }

    public Veterinario(String nome, String crmv) {
        atualizar(nome, crmv);
    }

    public final void atualizar(String nome, String crmv) {
        this.nome = nome;
        this.crmv = crmv;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getCrmv() {
        return crmv;
    }
}
