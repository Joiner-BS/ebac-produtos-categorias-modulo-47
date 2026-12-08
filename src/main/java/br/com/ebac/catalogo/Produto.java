package br.com.ebac.catalogo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/**
 * Representa um produto associado a uma categoria.
 */
@Entity
@Table(name = "produtos")
public class Produto {

    // Identificador gerado pelo banco ao salvar o produto.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Nome obrigatório, com até 150 caracteres.
    @Column(nullable = false, length = 150)
    private String nome;

    // Descrição opcional, com até 1000 caracteres.
    @Column(length = 1000)
    private String descricao;

    // Valor decimal exato, com duas casas decimais.
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal preco;

    /*
     * Muitos produtos podem compartilhar uma categoria.
     *
     * LAZY adia o carregamento dos dados da categoria
     * até que sejam necessários.
     *
     * Não usamos cascade: salvar ou excluir um produto
     * não deve salvar ou excluir automaticamente sua categoria.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    // Construtor sem argumentos exigido pelo JPA.
    protected Produto() {
    }

    /**
     * Cria um produto associado a uma categoria
     * previamente cadastrada.
     */
    public Produto(
            String nome,
            String descricao,
            BigDecimal preco,
            Categoria categoria) {

        this.nome = nome;
        this.descricao = descricao;
        this.preco = preco;
        this.categoria = categoria;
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

    public BigDecimal getPreco() {
        return preco;
    }

    public Categoria getCategoria() {
        return categoria;
    }
}