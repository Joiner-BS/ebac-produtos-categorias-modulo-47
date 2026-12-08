package br.com.ebac.catalogo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Representa uma categoria que pode ser compartilhada
 * por vários produtos.
 */
@Entity
@Table(name = "categorias")
public class Categoria {

    // Chave primária da tabela.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Nome obrigatório, com até 100 caracteres no banco.
    @Column(nullable = false, length = 100)
    private String nome;

    // Descrição opcional, com até 1000 caracteres.
    @Column(length = 1000)
    private String descricao;

    /**
     * Construtor sem argumentos exigido pelo JPA.
     * protected permite seu uso pelo mecanismo de persistência.
     */
    protected Categoria() {
    }

    /**
     * Cria uma categoria.
     * O identificador será gerado pelo banco ao salvar.
     */
    public Categoria(String nome, String descricao) {
        this.nome = nome;
        this.descricao = descricao;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }
}