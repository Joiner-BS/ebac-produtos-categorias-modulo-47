package br.com.ebac.catalogo;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Disponibiliza as operações de produtos por HTTP.
 */
@RestController
@RequestMapping("/produtos")
public class ProdutoController {

    private final ProdutoService produtoService;

    public ProdutoController(ProdutoService produtoService) {
        this.produtoService = produtoService;
    }

    /**
     * Cadastra um produto em uma categoria existente.
     */
    @PostMapping
    public ResponseEntity<ProdutoResponse> save(
            @RequestBody @Valid ProdutoRequest dados) {

        ProdutoResponse produto = produtoService.save(dados);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(produto);
    }

    /**
     * Cadastra de 1 a 100 produtos na mesma transação.
     * Valida também cada elemento da lista.
     */
    @PostMapping("/lote")
    public ResponseEntity<List<ProdutoResponse>> saveAll(
            @RequestBody
            @NotEmpty
            @Size(max = 100)
            List<@NotNull @Valid ProdutoRequest> dados) {

        List<ProdutoResponse> produtos =
                produtoService.saveAll(dados);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(produtos);
    }

    /**
     * Consulta um produto pelo ID.
     * Retorna também a identificação e o nome da categoria.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ProdutoResponse> findById(
            @PathVariable("id") Long id) {

        return ResponseEntity.ok(
                produtoService.findById(id)
        );
    }

    /**
     * Consulta produtos com filtro, paginação e ordenação.
     *
     * Todos os parâmetros são opcionais porque possuem
     * valores padrão definidos em @RequestParam.
     */
    @GetMapping
    public ResponseEntity<Page<ProdutoResponse>> buscarPorNome(
            @RequestParam(name = "nome", defaultValue = "")
            String nome,

            @RequestParam(name = "page", defaultValue = "0")
            int page,

            @RequestParam(name = "size", defaultValue = "10")
            int size,

            @RequestParam(name = "ordenarPor", defaultValue = "id")
            String ordenarPor,

            @RequestParam(name = "direcao", defaultValue = "asc")
            String direcao) {

        Page<ProdutoResponse> produtos =
                produtoService.buscarPorNome(
                        nome,
                        page,
                        size,
                        ordenarPor,
                        direcao
                );

        return ResponseEntity.ok(produtos);
    }

    /**
     * Exclui o produto e preserva sua categoria.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable("id") Long id) {

        produtoService.delete(id);

        return ResponseEntity.noContent().build();
    }
}
