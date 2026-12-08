package br.com.ebac.catalogo;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Implementa as operações de categorias e suas regras de negócio.
 */
@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final ProdutoRepository produtoRepository;

    // O Spring fornece os repositórios por meio do construtor.
    public CategoriaService(
            CategoriaRepository categoriaRepository,
            ProdutoRepository produtoRepository) {

        this.categoriaRepository = categoriaRepository;
        this.produtoRepository = produtoRepository;
    }

    /**
     * Salva uma categoria e retorna seus dados.
     * A transação é confirmada ao concluir o método com sucesso.
     */
    @Transactional
    public CategoriaResponse save(CategoriaRequest dados) {

        Categoria categoria = new Categoria(
                dados.nome().strip(),
                dados.descricao()
        );

        Categoria salva = categoriaRepository.save(categoria);

        return toResponse(salva);
    }

    /**
     * Salva várias categorias na mesma transação.
     * Uma falha que provoque rollback desfaz o conjunto.
     */
    @Transactional
    public List<CategoriaResponse> saveAll(
            List<CategoriaRequest> dados) {

        // Converte cada objeto de entrada em uma entidade.
        List<Categoria> categorias = dados.stream()
                .map(item -> new Categoria(
                        item.nome().strip(),
                        item.descricao()
                ))
                .toList();

        List<Categoria> salvas =
                categoriaRepository.saveAll(categorias);

        // Retorna DTOs, sem expor as entidades JPA.
        return salvas.stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Consulta uma categoria pelo identificador.
     * readOnly indica que esta operação é de leitura.
     */
    @Transactional(readOnly = true)
    public CategoriaResponse findById(Long id) {

        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Categoria não encontrada."
                ));

        return toResponse(categoria);
    }

    /**
     * Exclui uma categoria somente quando não há produtos
     * associados a ela.
     */
    @Transactional
    public void delete(Long id) {

        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Categoria não encontrada."
                ));

        // Uma categoria compartilhada não deve ser removida
        // enquanto houver produtos que dependam dela.
        if (produtoRepository.existsByCategoriaId(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Categoria possui produtos associados."
            );
        }

        categoriaRepository.delete(categoria);
    }

    /**
     * Converte a entidade persistente para o formato de resposta.
     */
    private CategoriaResponse toResponse(Categoria categoria) {

        return new CategoriaResponse(
                categoria.getId(),
                categoria.getNome(),
                categoria.getDescricao()
        );
    }
}