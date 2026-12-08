package br.com.ebac.catalogo;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Recebe as requisições HTTP relacionadas às categorias.
 * As regras de negócio permanecem no serviço.
 */
@RestController
@RequestMapping("/categorias")
public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    /**
     * Cadastra uma categoria.
     * @Valid solicita a validação dos campos do DTO.
     */
    @PostMapping
    public ResponseEntity<CategoriaResponse> save(
            @RequestBody @Valid CategoriaRequest dados) {

        CategoriaResponse categoria = categoriaService.save(dados);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(categoria);
    }

    /**
     * Cadastra de 1 a 100 categorias na mesma operação.
     *
     * @NotNull impede elementos nulos na lista.
     * @Valid valida os campos de cada categoria recebida.
     */
    @PostMapping("/lote")
    public ResponseEntity<List<CategoriaResponse>> saveAll(
            @RequestBody
            @NotEmpty
            @Size(max = 100)
            List<@NotNull @Valid CategoriaRequest> dados) {

        List<CategoriaResponse> categorias =
                categoriaService.saveAll(dados);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(categorias);
    }

    /**
     * Consulta uma categoria pelo identificador.
     * O serviço retorna 404 quando ela não existe.
     */
    @GetMapping("/{id}")
    public ResponseEntity<CategoriaResponse> findById(
            @PathVariable("id") Long id) {

        return ResponseEntity.ok(
                categoriaService.findById(id)
        );
    }

    /**
     * Exclui uma categoria sem produtos associados.
     * Retorna 204, sem corpo, quando a exclusão é concluída.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable("id") Long id) {

        categoriaService.delete(id);

        return ResponseEntity.noContent().build();
    }
}
