package br.com.ebac.catalogo;

/**
 * Dados da categoria apresentados nas respostas da API.
 */
public record CategoriaResponse(
        Long id,
        String nome,
        String descricao
) {
}