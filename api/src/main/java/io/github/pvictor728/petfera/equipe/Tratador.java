package io.github.pvictor728.petfera.equipe;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Tratador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;

    @Enumerated(EnumType.STRING)
    private NivelSeguranca nivel;

    protected Tratador() {
        // exigido pelo JPA
    }

    public Tratador(String nome, NivelSeguranca nivel) {
        atualizar(nome, nivel);
    }

    public final void atualizar(String nome, NivelSeguranca nivel) {
        this.nome = nome;
        this.nivel = nivel;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public NivelSeguranca getNivel() {
        return nivel;
    }
}
