package br.com.ebac.catalogo;

import java.math.BigDecimal;

/**
 * Dados apresentados nas respostas de produtos.
 *
 * Inclui a identificação e o nome da categoria,
 * sem enviar a entidade JPA diretamente ao cliente.
 */
public record ProdutoResponse(
        Long id,
        String nome,
        String descricao,
        BigDecimal preco,
        Long categoriaId,
        String categoriaNome
) {
}