package io.github.pvictor728.petfera.animal;

import io.github.pvictor728.petfera.equipe.NivelSeguranca;
import io.github.pvictor728.petfera.equipe.Tratador;
import io.github.pvictor728.petfera.equipe.Veterinario;
import io.github.pvictor728.petfera.erro.RegraNegocioException;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.ManyToOne;

@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "classe")
public abstract class Animal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(insertable = false, updatable = false)
    private Classe classe;

    private String nome;
    private String especie;
    private String nomeCientifico;

    @Enumerated(EnumType.STRING)
    private Sexo sexo;

    @Enumerated(EnumType.STRING)
    private Nutricao nutricao;

    @Enumerated(EnumType.STRING)
    private RiscoExtincao riscoExtincao;

    private boolean perigoso;

    @Embedded
    private Origem origem;

    @ManyToOne(fetch = FetchType.LAZY)
    private Veterinario veterinario;

    @ManyToOne(fetch = FetchType.LAZY)
    private Tratador tratador;

    /** Nível exigido do tratador quando o animal não é perigoso. */
    protected abstract NivelSeguranca nivelDaClasse();

    protected abstract Caracteristicas getCaracteristicas();

    protected abstract void setCaracteristicas(Caracteristicas caracteristicas);

    static Animal novo(DadosAnimal dados, Veterinario veterinario, Tratador tratador) {
        Animal animal = switch (dados.caracteristicas()) {
            case Caracteristicas.DeAnfibio c -> new Anfibio();
            case Caracteristicas.DeAve c -> new Ave();
            case Caracteristicas.DeMamifero c -> new Mamifero();
            case Caracteristicas.DeReptil c -> new Reptil();
        };
        animal.atualizar(dados, veterinario, tratador);
        return animal;
    }

    void atualizar(DadosAnimal dados, Veterinario veterinario, Tratador tratador) {
        if (dados.origem().tipo() == Origem.Tipo.NATIVO && !dados.origem().permissaoIbama()) {
            throw new RegraNegocioException("Animal nativo precisa de permissão do Ibama");
        }
        nome = dados.nome();
        especie = dados.especie();
        nomeCientifico = dados.nomeCientifico();
        sexo = dados.sexo();
        nutricao = dados.nutricao();
        riscoExtincao = dados.riscoExtincao();
        perigoso = dados.perigoso();
        origem = dados.origem();
        setCaracteristicas(dados.caracteristicas());

        if (!tratador.getNivel().atende(nivelMinimo())) {
            throw new RegraNegocioException(nome + " exige tratador de nível " + nivelMinimo()
                    + " ou maior, e " + tratador.getNome() + " tem nível " + tratador.getNivel());
        }
        this.veterinario = veterinario;
        this.tratador = tratador;
    }

    public NivelSeguranca nivelMinimo() {
        return perigoso ? NivelSeguranca.VERMELHO : nivelDaClasse();
    }

    static RegraNegocioException classeDiferente() {
        return new RegraNegocioException("A classe de um animal cadastrado não pode mudar");
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEspecie() {
        return especie;
    }

    public String getNomeCientifico() {
        return nomeCientifico;
    }

    public Sexo getSexo() {
        return sexo;
    }

    public Nutricao getNutricao() {
        return nutricao;
    }

    public RiscoExtincao getRiscoExtincao() {
        return riscoExtincao;
    }

    public boolean isPerigoso() {
        return perigoso;
    }

    public Origem getOrigem() {
        return origem;
    }

    public Veterinario getVeterinario() {
        return veterinario;
    }

    public Tratador getTratador() {
        return tratador;
    }
}
