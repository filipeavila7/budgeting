# Budgeting API

API REST para gerenciamento de transações financeiras com integração de Inteligência Artificial. O projeto permite cadastrar e consultar transações por meio de requisições HTTP ou utilizando comandos de voz.

A aplicação utiliza modelos do **Google Gemini** para transcrever áudios, interpretar as solicitações do usuário, executar operações na API por meio de ferramentas (*Tool Calling*) e retornar uma resposta em áudio.

## Funcionalidades

- Cadastro de transações financeiras.
- Consulta de transações filtradas por categoria.
- Paginação na consulta de transações.
- Envio de áudio para processamento por Inteligência Artificial.
- Transcrição de áudio para texto em português brasileiro.
- Interpretação da solicitação utilizando um modelo de linguagem.
- Execução de operações por meio de ferramentas disponibilizadas ao modelo:
  - **registerTransaction:** registra uma nova transação.
  - **listTransactionsByCategory:** consulta transações de uma categoria.
- Conversão da resposta gerada pela IA em áudio.

## Tecnologias utilizadas

- **Java:** linguagem de programação.
- **Spring Boot:** desenvolvimento da API REST e gerenciamento da aplicação.
- **Spring AI:** integração com modelos de Inteligência Artificial e implementação de Tool Calling.
- **Google Gemini:** modelo de linguagem, transcrição de áudio e geração de voz.
- **Spring Data JPA:** persistência e consultas ao banco de dados.
- **MySQL:** banco de dados relacional.
- **JUnit e Mockito:** testes unitários dos casos de uso.
- **Docker:** inicialização do banco de dados em ambiente containerizado.

### Responsabilidade de cada camada

| Pacote | Responsabilidade |
|---|---|
| `domain` | Contém as entidades, enumerações e regras de negócio da aplicação. |
| `application` | Contém os casos de uso e os objetos utilizados na comunicação entre as camadas. |
| `application.input` | Define os dados de entrada necessários para executar os casos de uso. |
| `application.output` | Define os dados retornados pelos casos de uso. |
| `application.usecases` | Implementa as operações da aplicação, como cadastrar e consultar transações. |
| `infra.http.controller` | Expõe os endpoints REST. |
| `infra.http.request` | Define os contratos de entrada das requisições HTTP. |
| `infra.http.response` | Define os contratos de resposta da API. |

## Como executar

### Pré-requisitos

- Java 25.
- Gradle (o projeto possui Gradle Wrapper).
- MySQL 8 ou superior.
- Uma chave de API do Google Gemini.
- Docker e Docker Compose, caso opte por executar o banco de dados em container.

### 1. Configurar as variáveis de ambiente

Crie um arquivo `.env` na raiz do projeto utilizando o arquivo `.env.example` como referência.

Exemplo:

```env
GEMINI_API_KEY=sua_chave_do_gemini

DB_USERNAME=app
DB_PASSWORD=app
DB_URL=jdbc:mysql://localhost:3306/budgeting
```

Atualmente, a aplicação utiliza exclusivamente a API do **Google Gemini**, conforme a configuração presente no `application.properties`.

**Importante:** não envie seu arquivo `.env` para o GitHub. Ele contém credenciais privadas.

### 2. Inicializar o banco de dados

Você pode utilizar um banco MySQL instalado localmente ou inicializar um container com Docker.

**Opção A — Docker**

Com o Docker em execução, utilize o seguinte comando na raiz do projeto:

```bash
docker compose up -d
```

Exemplo de configuração do `compose.yaml`:

```yaml
services:
  mysql:
    image: mysql:8
    container_name: budgeting-mysql
    restart: unless-stopped
    environment:
      MYSQL_ROOT_PASSWORD: root
      MYSQL_DATABASE: budgeting
      MYSQL_USER: app
      MYSQL_PASSWORD: app
    ports:
      - "3306:3306"
    volumes:
      - budgeting_data:/var/lib/mysql

volumes:
  budgeting_data:
```

**Opção B — MySQL local**

Caso já possua o MySQL instalado, basta criar um banco de dados chamado `budgeting` e configurar as variáveis `DB_USERNAME`, `DB_PASSWORD` e `DB_URL` de acordo com sua instalação.

### 3. Executar a aplicação

Na raiz do projeto, execute:

```bash
./gradlew bootRun
```

No Windows PowerShell:

```powershell
.\gradlew.bat bootRun
```

A aplicação será iniciada utilizando as configurações do `application.properties`.

## Endpoints

Base URL:

```text
http://localhost:8080
```

### Cadastrar transação

`POST /transactions`

Cadastra uma nova transação financeira.

Exemplo de requisição:

```json
{
  "description": "Compra no supermercado",
  "category": "GROCERIES",
  "amount": 15000
}
```

O campo `amount` representa o valor em unidades menores da moeda. Por exemplo, `15000` representa R$ 150,00, caso essa seja a convenção utilizada pela aplicação.

Resposta:

```json
{
  "id": "identificador-da-transacao",
  "description": "Compra no supermercado",
  "category": "GROCERIES",
  "value": 15000
}
```

### Consultar transações por categoria

`GET /transactions?category=FOOD`

Retorna as transações de uma categoria específica, com paginação.

Parâmetros de paginação:

| Parâmetro | Descrição | Padrão |
|---|---|---|
| `page` | Número da página | `0` |
| `size` | Quantidade de registros | `12` |

Exemplo:

```http
GET /transactions?category=FOOD&page=0&size=12
```

### Processar áudio com IA

`POST /transactions/ai`

Recebe um arquivo de áudio utilizando `multipart/form-data`.

Parâmetro:

| Campo | Tipo | Descrição |
|---|---|---|
| `file` | Arquivo | Áudio enviado para processamento. |

O processamento acontece nas seguintes etapas:

1. O áudio é enviado ao modelo de transcrição do Gemini.
2. O texto transcrito é enviado ao modelo de linguagem.
3. O modelo interpreta a solicitação e decide se precisa utilizar alguma ferramenta.
4. Caso necessário, executa uma das ferramentas disponibilizadas pela aplicação.
5. O modelo gera uma resposta textual.
6. A resposta é convertida em áudio pelo modelo de Text-to-Speech.
7. A API retorna o arquivo de áudio gerado.

Exemplos de solicitações por voz:

- "Registre uma despesa de cinquenta reais na categoria alimentação."
- "Liste minhas transações da categoria alimentação."

O modelo pode utilizar as ferramentas disponíveis para realizar as operações solicitadas, respeitando as funcionalidades implementadas na aplicação.

## Validações e testes

Uma das melhorias implementadas durante o desafio foi o fortalecimento da validação de dados e da cobertura de testes.

### Validação de entrada

Foram adicionadas validações em dois níveis:

- **Camada HTTP:** validação dos dados recebidos nos objetos de requisição, utilizando Bean Validation.
- **Camada de domínio/aplicação:** validação dos dados de entrada dos casos de uso, evitando que informações inválidas sejam utilizadas nas operações de negócio.

Entre as validações implementadas estão campos obrigatórios, limites de caracteres e valores positivos.

### Testes unitários

Foram implementados testes unitários para os casos de uso da aplicação, utilizando JUnit e Mockito.

Os testes verificam o comportamento das operações de negócio, incluindo o fluxo de cadastro e consulta de transações, sem depender de uma instância real do banco de dados.

Para executar os testes:

```bash
./gradlew test
```

No Windows:

```powershell
.\gradlew.bat test
```

## Como testar o fluxo principal

Uma maneira simples de testar a aplicação é:

1. Iniciar o banco de dados.
2. Executar a aplicação.
3. Enviar uma requisição `POST /transactions` para cadastrar uma transação.
4. Consultar a transação utilizando `GET /transactions?category=...`.
5. Enviar um áudio para `POST /transactions/ai`, descrevendo uma nova transação ou solicitando a listagem de transações.
6. Verificar se a operação foi executada e se a API retornou o áudio com a resposta.

Para testar o fluxo de IA, utilize uma ferramenta como Postman ou Insomnia e envie o arquivo no campo `file`, utilizando o tipo `multipart/form-data`.

## Aprendizados durante o desafio

Durante o desenvolvimento, aprofundei meus conhecimentos em:

- Desenvolvimento de APIs REST com Spring Boot.
- Organização de aplicações em camadas e separação de responsabilidades.
- Implementação de casos de uso e validação de regras de negócio.
- Escrita de testes unitários com JUnit e Mockito.
- Integração de modelos de Inteligência Artificial utilizando Spring AI.
- Utilização de Tool Calling para permitir que um modelo de linguagem execute operações da aplicação.
- Processamento de áudio com transcrição e conversão de texto em fala.
- Configuração de ambientes utilizando variáveis de ambiente e Docker.

O principal aprendizado foi entender como integrar um modelo de linguagem a uma aplicação real, permitindo que ele não apenas gere respostas, mas também interaja com funcionalidades implementadas no backend.

---

**Projeto desenvolvido como desafio final do curso, com melhorias próprias em validação de dados e testes unitários.**
