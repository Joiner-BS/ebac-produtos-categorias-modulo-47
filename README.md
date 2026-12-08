# Produtos e categorias — Módulo 47 EBAC

API de estudo com Spring Boot, JPA, Hibernate e PostgreSQL.

Permite cadastrar produtos e categorias, associá-los e consultar
produtos com filtro por nome, paginação e ordenação.

## Tecnologias

- Java 25
- Spring Boot
- Maven
- Spring Web
- Spring Data JPA / Hibernate
- PostgreSQL
- Jakarta Validation

## Modelo de dados

Categoria:
- id
- nome
- descricao

Produto:
- id
- nome
- descricao
- preco
- categoria

O relacionamento Produto → Categoria utiliza @ManyToOne.
A coluna categoria_id, definida por @JoinColumn, referencia a categoria.

Cada produto possui uma categoria obrigatória.
Uma categoria pode ser compartilhada por vários produtos.

O preço utiliza BigDecimal e uma coluna com precisão 12 e escala 2.

## Carregamento LAZY e EAGER

O relacionamento foi configurado com FetchType.LAZY.

Essa escolha permite adiar o carregamento da categoria até que
seus dados sejam necessários. EAGER exige o carregamento antecipado,
podendo buscar dados que determinada operação não utiliza.

A conversão de entidades para DTOs ocorre dentro dos métodos
transacionais dos serviços. Assim, o relacionamento LAZY pode ser
acessado enquanto o contexto de persistência está disponível.

A consulta paginada utiliza @EntityGraph(attributePaths = "categoria"),
pois sua resposta precisa do nome da categoria. Isso evita consultas
individuais adicionais para carregar a categoria de cada produto.

A configuração spring.jpa.open-in-view=false evita manter o contexto
de persistência aberto durante toda a requisição HTTP.

## Cascade e exclusão

Não foi utilizado CascadeType.ALL no relacionamento Produto → Categoria.

Como as categorias são compartilhadas, excluir um produto não deve
excluir sua categoria. O cadastro de um produto exige uma categoria
previamente persistida.

A exclusão de uma categoria com produtos associados é bloqueada com
HTTP 409 Conflict. A chave estrangeira também protege a integridade
do relacionamento no banco.

## Serviços e repositórios

CategoriaRepository e ProdutoRepository estendem JpaRepository.

CategoriaService e ProdutoService implementam:

- save: salva um registro.
- saveAll: salva uma lista na mesma transação.
- findById: consulta pelo identificador.
- delete: exclui um registro existente.

As operações de escrita utilizam @Transactional.
As consultas utilizam @Transactional(readOnly = true).

No cadastro em lote de produtos, todas as categorias são consultadas
antes da chamada a saveAll. Uma categoria inexistente impede a gravação
do lote.

## Consulta JPQL e paginação

ProdutoRepository possui uma consulta personalizada com @Query.

A busca utiliza parte do nome, sem diferenciar maiúsculas e minúsculas.
A consulta é escrita com os nomes da entidade e dos atributos Java.

O serviço utiliza PageRequest.of(page, size, ordenacao), com Sort.
O retorno Page inclui conteúdo e metadados, como total de elementos
e total de páginas.

Regras:
- A primeira página é 0.
- O tamanho deve estar entre 1 e 100.
- A ordenação permite id, nome ou preco.
- A direção permite asc ou desc.
- Um filtro vazio consulta todos os produtos, respeitando a paginação.
- Valores iguais de nome ou preço são desempatados pelo ID.

## Configuração

Prepare o PostgreSQL com:

- Host: localhost
- Porta: 5432
- Banco: ebac_modulo47
- Usuário proprietário: ebac_modulo47_app

Defina a variável de ambiente EBAC_MODULO47_DB_PASSWORD com a senha
desse usuário. Não inclua a senha real no repositório.

A aplicação utiliza a porta HTTP 8087.

A configuração spring.jpa.hibernate.ddl-auto=update cria ou atualiza
as tabelas para este exercício.

## Execução

No IntelliJ:

1. Abra o projeto e sincronize o Maven.
2. Configure o JDK 25.
3. Selecione a classe principal do pacote br.com.ebac.catalogo.
4. Configure EBAC_MODULO47_DB_PASSWORD na execução.
5. Inicie a aplicação.

Alternativamente, com a variável disponível no terminal:

Git Bash ou Linux/macOS:

```bash
./mvnw spring-boot:run
```

PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

## Endpoints

| Método | Rota | Operação |
|---|---|---|
| POST | /categorias | Cadastrar categoria |
| POST | /categorias/lote | Cadastrar categorias em lote |
| GET | /categorias/{id} | Consultar categoria |
| DELETE | /categorias/{id} | Excluir categoria sem produtos |
| POST | /produtos | Cadastrar produto |
| POST | /produtos/lote | Cadastrar produtos em lote |
| GET | /produtos/{id} | Consultar produto |
| GET | /produtos | Consultar com filtro e paginação |
| DELETE | /produtos/{id} | Excluir produto |

Os endpoints de lote recebem uma lista JSON, com 1 a 100 elementos.

## Exemplos no Postman

Utilize No Auth e Body → raw → JSON nos cadastros.

### Cadastrar categoria

POST http://localhost:8087/categorias

```json
{
  "nome": "Periféricos",
  "descricao": "Acessórios para computadores."
}
```

### Cadastrar produto

POST http://localhost:8087/produtos

Substitua categoriaId pelo ID retornado no cadastro da categoria.

```json
{
  "nome": "Mouse sem fio",
  "descricao": "Mouse óptico com conexão USB.",
  "preco": 89.90,
  "categoriaId": 1
}
```

### Consultar produtos

Primeira página com dois registros:

```text
GET http://localhost:8087/produtos?page=0&size=2
```

Ordenar pelo maior preço:

```text
GET http://localhost:8087/produtos?ordenarPor=preco&direcao=desc
```

Combinar filtro, paginação e ordenação:

```text
GET http://localhost:8087/produtos?nome=mouse&page=0&size=1&ordenarPor=preco&direcao=asc
```

## Respostas HTTP

- 200: consulta concluída, inclusive buscas com lista vazia.
- 201: cadastro concluído.
- 204: exclusão concluída, sem corpo na resposta.
- 400: dados ou parâmetros inválidos.
- 404: produto ou categoria não encontrados.
- 409: tentativa de excluir categoria com produtos associados.

## Verificações manuais realizadas

- Cadastro individual e consulta de categorias e produtos.
- Cadastro em lote das duas entidades.
- Associação de produtos a categorias existentes.
- Paginação sem repetição entre páginas.
- Ordenação crescente e decrescente por preço.
- Filtro por nome sem distinção de maiúsculas e minúsculas.
- Busca sem resultados.
- Bloqueio da exclusão de categoria em uso.
- Exclusão de categoria sem produtos.
- Exclusão de produto preservando sua categoria.
- Rejeição de lote com categoria inexistente, sem cadastro parcial.
- Rejeição de produto e parâmetros de consulta inválidos.

## Escopo

Exercício de persistência e consulta de dados.
Não inclui autenticação ou interface front-end.

Os registros de exemplo ficam no banco local e não são incluídos
automaticamente ao clonar o repositório.