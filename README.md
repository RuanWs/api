# PocketBudget

API REST de controle financeiro pessoal. Permite cadastrar usuários, gerenciar categorias e transações (receitas e despesas), consultar movimentações com filtros combinados e obter resumos financeiros por período.

Desenvolvida com Java e Spring Boot, utilizando PostgreSQL para persistência de dados e Spring Security com JWT para autenticação e autorização.


## Equipe

| Nome |
| :--- |
| Álvaro Felipe Farias Pimentel Filho |
| Guilherme Virgílio de Moura Alves |
| Mayck Mitchell Cavalcante da Silva |
| Ruan Welisson Nazario Teles |
| Vinicius da Silva |


## Tecnologias

- Java 21+
- Spring Boot 4.1.2
- Spring Web MVC
- Spring Data JPA / Hibernate
- Spring Security
- JWT (JSON Web Token)
- BCrypt para criptografia de senhas
- Bean Validation
- SpringDoc OpenAPI / Swagger UI
- PostgreSQL
- Maven (Maven Wrapper incluso, não precisa instalar o Maven)

## Funcionalidades

### Usuários e segurança

- Cadastro de usuários com CPF, nome e senha.
- Autenticação através de CPF e senha.
- Geração e validação de tokens JWT.
- Criptografia de senhas utilizando BCrypt.
- Controle de acesso por perfil (`USER` e `ADMIN`).
- Cadastro automático de um administrador inicial.
- Gerenciamento de usuários por administradores.

### Categorias

- CRUD completo de categorias.
- Classificação por tipo: `RECEITA` ou `DESPESA`.
- Listagem com filtro opcional por tipo.
- Validação de nomes duplicados.

### Transações

- CRUD completo de transações.
- Associação obrigatória com uma categoria.
- Paginação e ordenação dos resultados.
- Validação dos dados de entrada.

### Consultas financeiras

- Busca de transações com filtros combinados.
- Filtros por tipo, categoria, período, faixa de valor e texto na descrição.
- Resumo financeiro com receitas, despesas e saldo.
- Total e quantidade de transações por categoria.
- Ranking das maiores despesas.

### Outras funcionalidades

- Validação dos dados utilizando Bean Validation.
- Tratamento global de exceções.
- Respostas de erro padronizadas em JSON.
- Documentação da API através do Swagger UI.

## Regras de negócio

- Uma transação só pode utilizar uma categoria do mesmo tipo.
- Receitas devem utilizar categorias do tipo `RECEITA`.
- Despesas devem utilizar categorias do tipo `DESPESA`.
- Não podem existir duas categorias com o mesmo nome e tipo, ignorando maiúsculas e minúsculas.
- Não é possível excluir uma categoria que possui transações.
- Não é possível alterar o tipo de uma categoria que já possui transações.
- Se a data da transação não for informada, será utilizada a data atual.
- Nas consultas com período, se as datas não forem informadas, será utilizado o mês atual.
- Todo usuário cadastrado recebe automaticamente o perfil `USER`.
- Somente usuários com perfil `ADMIN` podem acessar os endpoints administrativos.

## Pré-requisitos

Instale antes:

- [Git](https://git-scm.com/)
- [JDK 21 ou superior](https://adoptium.net/)
- [PostgreSQL 14 ou superior](https://www.postgresql.org/download/)

O PostgreSQL deve estar em execução na porta `5432`.

Não é necessário instalar o Maven. O projeto utiliza o Maven Wrapper, que baixa a versão necessária automaticamente na primeira execução.

Para verificar as instalações:

```bash
git --version
java -version
psql --version
```

## Executando a aplicação

### 1. Clone o repositório

```bash
git clone https://github.com/lfernandonassau/NBF202602007.git
cd NBF202602007
```

### 2. Crie o banco de dados

O banco de dados precisa existir antes da inicialização da aplicação.

Crie o banco `controle_financeiro`:

Linux:

```bash
sudo -u postgres psql -c "CREATE DATABASE controle_financeiro;"
```

Windows ou macOS, utilizando o PostgreSQL ou pgAdmin:

```sql
CREATE DATABASE controle_financeiro;
```

### 3. Configure o PostgreSQL

O arquivo `src/main/resources/application.properties` já possui as seguintes configurações:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/controle_financeiro
spring.datasource.username=postgres
spring.datasource.password=171925
```

Para facilitar a execução do projeto acadêmico, as credenciais padrão são:

| Configuração | Valor |
|---|---|
| Banco de dados | `controle_financeiro` |
| Usuário PostgreSQL | `postgres` |
| Senha PostgreSQL | `171925` |
| Porta | `5432` |

A senha do usuário `postgres` na sua máquina precisa corresponder à configurada no projeto.

Caso necessário, altere a senha do PostgreSQL:

```bash
sudo -u postgres psql -c "ALTER USER postgres PASSWORD '171925';"
```

### 4. Inicie a aplicação

Linux / macOS:

```bash
chmod +x mvnw
./mvnw spring-boot:run
```

Windows:

```bash
mvnw.cmd spring-boot:run
```

Na inicialização, o Hibernate cria e atualiza automaticamente as tabelas necessárias.

O projeto também verifica se existe um administrador inicial cadastrado. Caso não exista, ele será criado automaticamente com as credenciais configuradas.

Se aparecer `Started PocketbudgetApplication` no final do log, a aplicação foi inicializada.

Alternativamente, abra o projeto no IntelliJ IDEA e execute a classe `PocketbudgetApplication`.

## Segurança e autenticação

A API utiliza Spring Security e JWT (JSON Web Token) para autenticação e autorização das requisições.

### Perfis de acesso

Existem dois níveis de acesso:

| Perfil | Permissões |
|---|---|
| USER | Acesso aos endpoints autenticados de categorias, transações e consultas |
| ADMIN | Acesso aos endpoints de gerenciamento de usuários e aos demais endpoints autenticados |

### Cadastro de usuário

O cadastro é público e pode ser realizado através de:

```http
POST /auth/cadastro
```

Exemplo de requisição:

```json
{
  "nome": "João",
  "cpf": "12345678901",
  "senha": "senha123"
}
```

Resposta esperada: HTTP `201 Created`.

O usuário recebe automaticamente o perfil `USER`.

Validações:

- Nome obrigatório.
- CPF obrigatório e com 11 dígitos numéricos.
- Senha obrigatória, com tamanho entre 6 e 72 caracteres.
- Não é permitido cadastrar dois usuários com o mesmo CPF.

As senhas são armazenadas utilizando BCrypt, não em texto puro.

### Login

Para realizar a autenticação:

```http
POST /auth/login
```

Exemplo:

```json
{
  "cpf": "12345678901",
  "senha": "senha123"
}
```

Resposta:

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9..."
}
```

Se as credenciais estiverem corretas, a API retorna um token JWT.

### Utilizando o token JWT

Depois do login, o token deve ser enviado no cabeçalho `Authorization` em todas as requisições protegidas:

```http
Authorization: Bearer SEU_TOKEN
```

Exemplo utilizando cURL:

```bash
curl http://localhost:8080/api/categorias \
  -H "Authorization: Bearer SEU_TOKEN"
```

O token possui validade padrão de **1 hora** (3.600.000 milissegundos).

Após a expiração, é necessário realizar o login novamente.

### Credenciais do administrador

Um administrador inicial é criado automaticamente na inicialização da aplicação, caso o CPF configurado ainda não esteja cadastrado.

Credenciais padrão do projeto acadêmico:

| Campo | Valor |
|---|---|
| CPF | `00000000000` |
| Senha | `admin123` |
| Perfil | `ADMIN` |

Essas credenciais são destinadas exclusivamente às demonstrações e avaliações do projeto acadêmico.

O administrador inicial é criado somente quando não existe um usuário com o CPF configurado. Alterações nas credenciais do arquivo de configuração não modificam automaticamente um administrador já existente no banco.

### Endpoints de autenticação

| Método | Endpoint | Descrição | Acesso |
|---|---|---|---|
| POST | `/auth/cadastro` | Cadastra um novo usuário | Público |
| POST | `/auth/login` | Realiza login e retorna JWT | Público |

### Endpoints administrativos

| Método | Endpoint | Descrição | Acesso |
|---|---|---|---|
| GET | `/ADMIN` | Lista os usuários cadastrados | ADMIN |
| PUT | `/ADMIN/{cpf}` | Atualiza nome e senha de um usuário | ADMIN |
| DELETE | `/ADMIN/{cpf}` | Exclui um usuário | ADMIN |

### Regras de segurança

- Cadastro e login são endpoints públicos.
- Os demais endpoints exigem autenticação.
- Usuários `USER` não podem acessar `/ADMIN/**`.
- Somente usuários `ADMIN` podem gerenciar outros usuários.
- Tokens inválidos, adulterados ou expirados não concedem acesso.
- Requisições sem autenticação válida recebem HTTP `401 Unauthorized`.
- Usuários autenticados sem permissão recebem HTTP `403 Forbidden`.
- A aplicação utiliza sessões stateless, sem armazenamento de sessões de usuários no servidor.

## Acessando a aplicação

A API fica disponível em:

```text
http://localhost:8080
```

A documentação OpenAPI está disponível em:

```text
http://localhost:8080/v3/api-docs
```

A interface Swagger UI está disponível em:

```text
http://localhost:8080/swagger-ui/index.html
```

**Importante:** a configuração atual do Spring Security protege todas as rotas, exceto `/auth/**`. Portanto, os recursos do Swagger também estão sujeitos à autenticação.

## Endpoints da API

Todas as rotas abaixo, exceto as de autenticação, exigem um token JWT válido.

### Categorias

| Método | Endpoint | Descrição |
|---|---|---|
| POST | `/api/categorias` | Cria uma categoria |
| GET | `/api/categorias` | Lista categorias |
| GET | `/api/categorias?tipo=RECEITA` | Lista categorias por tipo |
| GET | `/api/categorias/{id}` | Busca uma categoria pelo ID |
| PUT | `/api/categorias/{id}` | Atualiza uma categoria |
| DELETE | `/api/categorias/{id}` | Exclui uma categoria |

### Transações

| Método | Endpoint | Descrição |
|---|---|---|
| POST | `/api/transacoes` | Cria uma transação |
| GET | `/api/transacoes` | Lista transações com paginação |
| GET | `/api/transacoes/{id}` | Busca uma transação pelo ID |
| PUT | `/api/transacoes/{id}` | Atualiza uma transação |
| DELETE | `/api/transacoes/{id}` | Exclui uma transação |

A listagem utiliza paginação e ordenação.

Exemplo:

```text
/api/transacoes?page=0&size=10&sort=data,desc
```

### Consultas

| Método | Endpoint | Descrição |
|---|---|---|
| GET | `/api/consultas/transacoes` | Busca transações com filtros |
| GET | `/api/consultas/resumo` | Retorna receitas, despesas e saldo |
| GET | `/api/consultas/por-categoria` | Retorna totais e quantidades por categoria |
| GET | `/api/consultas/maiores-despesas` | Retorna as maiores despesas |

#### Filtros disponíveis

No endpoint `/api/consultas/transacoes`:

| Parâmetro | Descrição |
|---|---|
| `tipo` | Tipo da transação (`RECEITA` ou `DESPESA`) |
| `categoriaId` | ID da categoria |
| `dataInicio` | Data inicial |
| `dataFim` | Data final |
| `valorMin` | Valor mínimo |
| `valorMax` | Valor máximo |
| `texto` | Texto presente na descrição |
| `page` | Página |
| `size` | Quantidade de resultados por página |
| `sort` | Campo e direção da ordenação |

Exemplo:

```text
/api/consultas/transacoes?tipo=DESPESA&valorMin=10&valorMax=100&texto=Almoço
```

#### Resumo financeiro

```text
/api/consultas/resumo?inicio=2026-12-01&fim=2026-12-31
```

Retorna receitas, despesas e saldo do período.

#### Totais por categoria

```text
/api/consultas/por-categoria?inicio=2026-12-01&fim=2026-12-31
```

#### Maiores despesas

```text
/api/consultas/maiores-despesas?limite=5&inicio=2026-12-01&fim=2026-12-31
```

O limite padrão é 5.

As datas utilizam o formato `AAAA-MM-DD`.

## Exemplos de requisições

Os exemplos abaixo consideram que o usuário já realizou o login e possui um JWT válido.

### Criar categoria

```http
POST /api/categorias
Authorization: Bearer SEU_TOKEN
Content-Type: application/json
```

Corpo:

```json
{
  "nome": "Alimentação",
  "tipo": "DESPESA"
}
```

### Criar transação

```http
POST /api/transacoes
Authorization: Bearer SEU_TOKEN
Content-Type: application/json
```

Corpo:

```json
{
  "descricao": "Almoço",
  "valor": 35.90,
  "data": "2026-12-03",
  "tipo": "DESPESA",
  "categoriaId": 1
}
```

Se a data não for informada, será utilizada a data atual.

## Formato de erro

A API possui tratamento global de exceções, retornando respostas padronizadas em JSON.

Exemplo:

```json
{
  "timestamp": "2026-12-03T08:40:00",
  "status": 400,
  "erro": "Bad Request",
  "mensagem": "Dados inválidos",
  "campos": {
    "valor": "valor deve ser maior que zero"
  }
}
```

### Principais códigos HTTP

| Status | Descrição |
|---|---|
| 200 | Requisição realizada com sucesso |
| 201 | Recurso criado com sucesso |
| 204 | Recurso excluído com sucesso |
| 400 | Dados inválidos, JSON malformado ou parâmetros incorretos |
| 401 | Falha de autenticação ou credenciais inválidas |
| 403 | Usuário autenticado sem permissão de acesso |
| 404 | Recurso não encontrado |
| 409 | Violação de restrição do banco de dados |
| 422 | Regra de negócio violada |

## Configuração

As configurações da aplicação estão centralizadas em:

```text
src/main/resources/application.properties
```

### Propriedades disponíveis

| Propriedade | Valor padrão | Descrição |
|---|---|---|
| `spring.datasource.url` | `jdbc:postgresql://localhost:5432/controle_financeiro` | Endereço do banco |
| `spring.datasource.username` | `postgres` | Usuário PostgreSQL |
| `spring.datasource.password` | `171925` | Senha PostgreSQL |
| `spring.jpa.hibernate.ddl-auto` | `update` | Atualização automática das tabelas |
| `spring.jpa.show-sql` | `true` | Exibe comandos SQL no console |
| `api.security.token.secret` | Segredo Base64 configurado no projeto | Chave de assinatura JWT |
| `api.security.token.expiration` | `3600000` | Expiração do token em milissegundos |
| `app.admin.cpf` | `00000000000` | CPF do administrador inicial |
| `app.admin.senha` | `admin123` | Senha do administrador inicial |

### Variáveis de ambiente opcionais

As configurações de segurança permitem sobrescrever os valores padrão através das seguintes variáveis:

| Variável | Finalidade |
|---|---|
| `JWT_SECRET` | Segredo utilizado na assinatura JWT |
| `JWT_EXPIRATION` | Tempo de validade do token |
| `ADMIN_CPF` | CPF do administrador inicial |
| `ADMIN_SENHA` | Senha do administrador inicial |

Os valores padrão estão disponíveis para facilitar a execução e demonstração do projeto acadêmico.

## Possíveis erros

### `FATAL: password authentication failed for user "postgres"`

A senha configurada no `application.properties` não corresponde à senha do PostgreSQL.

Solução:

```bash
sudo -u postgres psql -c "ALTER USER postgres PASSWORD '171925';"
```

### `FATAL: database "controle_financeiro" does not exist`

O banco ainda não foi criado.

Solução:

```bash
sudo -u postgres psql -c "CREATE DATABASE controle_financeiro;"
```

### `Connection to localhost:5432 refused`

O PostgreSQL não está em execução ou está utilizando outra porta.

Linux:

```bash
sudo systemctl start postgresql
sudo systemctl status postgresql
```

Windows: abra os Serviços e inicie o serviço do PostgreSQL.

### `Port 8080 was already in use`

Outro programa está utilizando a porta 8080.

Altere a porta no `application.properties`:

```properties
server.port=8081
```

### `401 Unauthorized`

A requisição não possui um JWT válido.

Verifique:

- Se realizou o login.
- Se enviou o cabeçalho `Authorization`.
- Se utilizou o prefixo `Bearer`.
- Se o token não expirou.
- Se o segredo JWT utilizado pela aplicação corresponde ao segredo com o qual o token foi gerado.

### `403 Forbidden`

O usuário está autenticado, mas não possui permissão para acessar o recurso.

Por exemplo, um usuário com perfil `USER` não pode acessar `/ADMIN/**`.

### `release version 21 not supported` ou `invalid target release`

A versão do Java instalada é inferior à exigida pelo projeto.

Instale o JDK 21 ou superior e confira:

```bash
java -version
```

Se existirem várias versões instaladas, confira também a variável `JAVA_HOME`.

### `./mvnw: Permission denied`

O Maven Wrapper não possui permissão de execução.

Solução:

```bash
chmod +x mvnw
./mvnw spring-boot:run
```

### Erro ao baixar dependências (`Could not transfer artifact`)

O Maven não conseguiu acessar os repositórios para baixar as dependências.

Confira a conexão com a internet e tente novamente:

```bash
./mvnw clean compile
```

### Swagger não abre

Verifique:

- Se a aplicação foi inicializada corretamente.
- Se está utilizando a porta correta.
- Se a configuração de segurança está permitindo o acesso aos recursos da documentação.
- Se o endereço utilizado é `/swagger-ui/index.html`.

### `422` com erro de categoria e transação

A categoria selecionada possui um tipo diferente do tipo da transação.

Uma despesa precisa utilizar uma categoria `DESPESA`, e uma receita precisa utilizar uma categoria `RECEITA`.

Consulte:

```text
GET /api/categorias?tipo=DESPESA
```

### `422` ao excluir uma categoria

Não é possível excluir uma categoria que possui transações associadas.

Exclua ou mova as transações antes de tentar novamente.

## Testes

Para executar os testes automatizados:

```bash
./mvnw test
```

Os testes que inicializam o contexto Spring também precisam de um PostgreSQL ativo e configurado.

## Parando a aplicação

No terminal em que a aplicação está sendo executada:

```text
Ctrl + C
```

No IntelliJ IDEA, clique no botão de parar na janela Run.

Para parar o PostgreSQL no Linux (opcional):

```bash
sudo systemctl stop postgresql
```

## Estrutura do projeto

```text
NBF202602007/
├── src/
│   ├── main/
│   │   ├── java/backendframworks/nassal/edu/pocketbudget/
│   │   │   ├── controller/
│   │   │   │   ├── AutController.java
│   │   │   │   ├── UsuarioController.java
│   │   │   │   ├── CategoriaController.java
│   │   │   │   ├── TransacaoController.java
│   │   │   │   └── ConsultaController.java
│   │   │   ├── service/
│   │   │   ├── repository/
│   │   │   ├── security/
│   │   │   ├── entity/
│   │   │   ├── dto/
│   │   │   ├── mapper/
│   │   │   ├── exception/
│   │   │   └── PocketbudgetApplication.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
├── .mvn/
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

## Projeto acadêmico

PocketBudget é um projeto acadêmico desenvolvido como parte das atividades da disciplina de Back-End Frameworks, utilizando Java, Spring Boot e PostgreSQL para demonstrar conceitos de desenvolvimento de APIs REST, persistência de dados, regras de negócio, autenticação e autorização.# api
