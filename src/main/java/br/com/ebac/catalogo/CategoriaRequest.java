package br.com.ebac.catalogo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Dados recebidos para cadastrar uma categoria.
 * O identificador será gerado pelo banco.
 */
public record CategoriaRequest(

        // O nome é obrigatório e deve respeitar o limite da coluna.
        @NotBlank
        @Size(max = 100)
        String nome,

        // A descrição é opcional.
        @Size(max = 1000)
        String descricao
) {
}