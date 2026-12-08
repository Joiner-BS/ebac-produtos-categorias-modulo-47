package br.com.ebac.catalogo;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Disponibiliza operações de persistência e consultas de produtos.
 */
public interface ProdutoRepository
        extends JpaRepository<Produto, Long> {

    /**
     * Busca produtos cujo nome contenha o texto informado,
     * sem diferenciar letras maiúsculas de minúsculas.
     *
     * A consulta usa JPQL: Produto e nome são os nomes
     * da entidade Java e de seu atributo.
     *
     * Pageable transporta página, tamanho e ordenação.
     * Page contém os produtos e as informações de paginação.
     *
     * countQuery calcula o total de produtos encontrados.
     */
    @EntityGraph(attributePaths = "categoria")
    @Query(
            value = """
                    SELECT p
                    FROM Produto p
                    WHERE LOWER(p.nome)
                        LIKE LOWER(CONCAT('%', :nome, '%'))
                    """,
            countQuery = """
                    SELECT COUNT(p)
                    FROM Produto p
                    WHERE LOWER(p.nome)
                        LIKE LOWER(CONCAT('%', :nome, '%'))
                    """
    )
    Page<Produto> buscarPorNome(
            @Param("nome") String nome,
            Pageable pageable
    );

    /**
     * Verifica se existem produtos associados à categoria.
     * Será utilizado para impedir a exclusão de categorias em uso.
     */
    boolean existsByCategoriaId(Long categoriaId);
}
