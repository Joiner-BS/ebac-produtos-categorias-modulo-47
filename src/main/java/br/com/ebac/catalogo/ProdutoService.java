package br.com.ebac.catalogo;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;

/**
 * Implementa as operações de produtos e a consulta paginada.
 */
@Service
public class ProdutoService {

    // Somente estes atributos poderão ser usados na ordenação.
    private static final Set<String> CAMPOS_ORDENACAO =
            Set.of("id", "nome", "preco");

    private final ProdutoRepository produtoRepository;
    private final CategoriaRepository categoriaRepository;

    public ProdutoService(
            ProdutoRepository produtoRepository,
            CategoriaRepository categoriaRepository) {

        this.produtoRepository = produtoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    /**
     * Salva um produto associado a uma categoria existente.
     */
    @Transactional
    public ProdutoResponse save(ProdutoRequest dados) {

        Produto produto = toEntity(dados);
        Produto salvo = produtoRepository.save(produto);

        return toResponse(salvo);
    }

    /**
     * Salva vários produtos na mesma transação.
     * Se uma categoria não existir, a operação é interrompida
     * e nenhum produto desse conjunto será confirmado.
     */
    @Transactional
    public List<ProdutoResponse> saveAll(
            List<ProdutoRequest> dados) {

        List<Produto> produtos = dados.stream()
                .map(this::toEntity)
                .toList();

        List<Produto> salvos = produtoRepository.saveAll(produtos);

        return salvos.stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Consulta um produto e converte sua categoria para o DTO
     * enquanto o contexto de persistência está disponível.
     */
    @Transactional(readOnly = true)
    public ProdutoResponse findById(Long id) {

        Produto produto = buscarEntidade(id);

        return toResponse(produto);
    }

    /**
     * Exclui somente o produto.
     * A categoria permanece cadastrada, pois não há cascade REMOVE.
     */
    @Transactional
    public void delete(Long id) {

        Produto produto = buscarEntidade(id);
        produtoRepository.delete(produto);
    }

    /**
     * Filtra pelo nome e retorna uma página de produtos.
     * A primeira página tem índice zero.
     */
    @Transactional(readOnly = true)
    public Page<ProdutoResponse> buscarPorNome(
            String nome,
            int page,
            int size,
            String ordenarPor,
            String direcao) {

        // Evita páginas negativas e consultas excessivamente grandes.
        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A página deve ser >= 0 e o tamanho entre 1 e 100."
            );
        }

        // Restringe a ordenação aos atributos permitidos.
        if (!CAMPOS_ORDENACAO.contains(ordenarPor)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Ordenação permitida por id, nome ou preco."
            );
        }

        // Aceita asc e desc, independentemente de maiúsculas.
        if (!"asc".equalsIgnoreCase(direcao)
                && !"desc".equalsIgnoreCase(direcao)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A direção deve ser asc ou desc."
            );
        }

        Sort.Direction sentido =
                Sort.Direction.fromString(direcao);

        Sort ordenacao = Sort.by(sentido, ordenarPor);

        // Desempata valores iguais pelo ID para estabilizar a ordem.
        if (!"id".equals(ordenarPor)) {
            ordenacao = ordenacao.and(Sort.by("id"));
        }

        // Define página, quantidade de registros e ordenação.
        Pageable pageable = PageRequest.of(page, size, ordenacao);

        // Texto vazio permite consultar todos, ainda com paginação.
        String filtro = nome == null ? "" : nome.strip();

        Page<Produto> produtos =
                produtoRepository.buscarPorNome(filtro, pageable);

        // Converte o conteúdo e preserva os metadados da página.
        return produtos.map(this::toResponse);
    }

    /**
     * Recupera uma entidade ou informa que o produto não existe.
     */
    private Produto buscarEntidade(Long id) {

        return produtoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Produto não encontrado."
                ));
    }

    /**
     * Busca a categoria informada e monta a entidade do produto.
     * Nenhuma categoria é criada automaticamente.
     */
    private Produto toEntity(ProdutoRequest dados) {

        Categoria categoria = categoriaRepository
                .findById(dados.categoriaId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Categoria não encontrada."
                ));

        return new Produto(
                dados.nome().strip(),
                dados.descricao(),
                dados.preco(),
                categoria
        );
    }

    /**
     * Acessa a categoria dentro da transação do método público.
     * Isso permite carregar a associação LAZY quando necessário.
     */
    private ProdutoResponse toResponse(Produto produto) {

        Categoria categoria = produto.getCategoria();

        return new ProdutoResponse(
                produto.getId(),
                produto.getNome(),
                produto.getDescricao(),
                produto.getPreco(),
                categoria.getId(),
                categoria.getNome()
        );
    }
}
