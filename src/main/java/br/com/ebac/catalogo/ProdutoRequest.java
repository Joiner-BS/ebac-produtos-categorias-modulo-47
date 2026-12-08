package br.com.ebac.catalogo;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Dados recebidos para cadastrar um produto.
 */
public record ProdutoRequest(

        @NotBlank
        @Size(max = 150)
        String nome,

        @Size(max = 1000)
        String descricao,

        // O preço é obrigatório e deve ser de pelo menos 0,01.
        // Os limites correspondem à coluna DECIMAL(12, 2).
        @NotNull
        @DecimalMin("0.01")
        @Digits(integer = 10, fraction = 2)
        BigDecimal preco,

        // Recebemos o ID de uma categoria previamente cadastrada.
        // O serviço verificará se ela existe no banco.
        @NotNull
        @Positive
        Long categoriaId
) {
}