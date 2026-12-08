package br.com.ebac.catalogo;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Disponibiliza operações de persistência para Categoria.
 *
 * Categoria é o tipo da entidade.
 * Long é o tipo do identificador.
 *
 * O Spring Data fornece a implementação desta interface.
 */
public interface CategoriaRepository
        extends JpaRepository<Categoria, Long> {
}
