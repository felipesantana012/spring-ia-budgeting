# Budgeting com IA

Projeto de estudo para praticar desenvolvimento de APIs com Java e Spring Boot e explorar recursos de IA generativa. A aplicação registra transações financeiras, consulta gastos por categoria e demonstra como usar modelos de IA para transcrever áudio, interpretar uma descrição de gasto, acionar ferramentas da aplicação e gerar uma resposta em áudio.

> Este projeto é educacional. As rotas de demonstração de IA e as credenciais do banco definidas no Docker Compose não foram preparadas para uso em produção.

## O que o projeto demonstra

- API REST com Spring Boot.
- Separação entre controllers, casos de uso, domínio e persistência.
- Persistência de transações em MySQL com Spring Data JPA.
- Integração com modelos OpenAI usando Spring AI:
  - chat e tool calling para registrar ou consultar transações;
  - transcrição de áudio para texto;
  - síntese de texto para áudio MP3.
- Testes Spring Boot e testes de integração que podem chamar a API da OpenAI.

## Tecnologias

- Java 25
- Spring Boot 4.2.0
- Spring AI 2.0.0-M4
- Gradle 9.9.3 (via Gradle Wrapper)
- MySQL 9.6
- Docker Compose

## Pré-requisitos

1. Java 25 instalado e disponível no `PATH`.
2. Docker com Docker Compose instalado e em execução.
3. Uma chave de API da OpenAI, configurada na variável de ambiente `OPENAI_API_KEY`.
4. A porta `8080` livre para a API e a porta `3307` livre para o MySQL.

O projeto usa o Gradle Wrapper incluído; não é necessário instalar Gradle separadamente. Na inicialização, a integração Docker Compose do Spring Boot usa o arquivo `docker-compose.yaml` para iniciar o MySQL. O banco expõe a porta `3307` no computador e mantém os dados em um volume Docker chamado `transaction_data`.

## Configuração da chave OpenAI

Configure a variável no terminal em que você iniciará a aplicação. Não coloque sua chave no código nem a envie para o repositório.

**PowerShell (Windows):**

```powershell
$env:OPENAI_API_KEY = "sua-chave"
```

**Prompt de Comando (Windows):**

```bat
set OPENAI_API_KEY=sua-chave
```

**macOS/Linux (bash ou zsh):**

```bash
export OPENAI_API_KEY="sua-chave"
```

A aplicação usa `gpt-4o-mini` para chat, `whisper-1` para transcrição e `gpt-4o-mini-tts` para síntese de voz. Chamadas aos endpoints de IA e a execução dos testes de integração correspondentes podem consumir créditos da sua conta OpenAI.

## Executar localmente

Na raiz do projeto, abra um terminal com a variável `OPENAI_API_KEY` configurada e execute:

**Windows (PowerShell ou Prompt de Comando):**

```bat
.\gradlew.bat bootRun
```

**macOS/Linux:**

```bash
./gradlew bootRun
```

Quando a inicialização terminar, a API estará disponível em `http://localhost:8080`. O Spring Boot inicia o serviço do MySQL usando Docker Compose. Para encerrar, pare o processo da aplicação; o banco pode ser parado com `docker compose down`. Os dados persistidos no volume permanecem disponíveis na próxima inicialização.

## Endpoints

As categorias aceitas são `GROCERIES`, `PHARMA` e `AUTO`.

### Criar uma transação

`POST /transactions`

```http
Content-Type: application/json
```

```json
{
  "description": "Almoço",
  "category": "GROCERIES",
  "amount": 2590
}
```

O campo `amount` é um número inteiro (`long`). A anotação da ferramenta de IA descreve o valor como centavos; veja a observação em [Pontos de atenção](#pontos-de-atenção-identificados-na-revisão) sobre a conversão apresentada nas respostas.

### Listar transações por categoria

`GET /transactions/{category}`

Exemplo: `GET http://localhost:8080/transactions/AUTO`

### Registrar um gasto por áudio e receber resposta em áudio

`POST /transactions/ai`, `multipart/form-data`, campo `file`.

O fluxo transcreve o arquivo enviado, passa o texto ao chat com ferramentas para registrar ou consultar transações e devolve a resposta como MP3. A gravação pode ser enviada, por exemplo, com:

```bash
curl -X POST http://localhost:8080/transactions/ai \
  -F "file=@gasto.ogg" \
  --output resposta.mp3
```

### Endpoints demonstrativos de IA

| Método | Endpoint | Entrada e resposta |
|---|---|---|
| `POST` | `/api/transcribe` | `multipart/form-data`, campo `file`; retorna a transcrição em texto. |
| `POST` | `/api/sinthesize` | JSON `{"text":"Olá"}`; retorna áudio MP3. |
| `GET` | `/api/chat-client?prompt=...` | Envia um prompt pelo Spring AI `ChatClient` e retorna texto. |
| `GET` | `/api/chat-model?prompt=...` | Envia um prompt diretamente ao modelo de chat e retorna texto. |

Esses endpoints são exemplos para estudo; prompts devem ser codificados para URL quando necessário.

## Testes

Execute os testes com:

**Windows:**

```bat
.\gradlew.bat test
```

**macOS/Linux:**

```bash
./gradlew test
```

Os testes de chat, transcrição, síntese de voz e tool calling estão condicionados à variável `OPENAI_API_KEY`. Quando ela estiver configurada, esses testes fazem chamadas externas à OpenAI e podem gerar custos. Os testes Spring Boot também dependem da configuração local da aplicação e do MySQL via Docker Compose.

## Organização do código

```text
src/
├── main/
│   ├── java/springia/budgeting/
│   │   ├── application/       # Casos de uso e modelos de entrada/saída
│   │   ├── controllerTest/    # Controllers demonstrativos dos recursos de IA
│   │   ├── domain/            # Transação, categoria e contrato do repositório
│   │   └── infrastructure/    # API HTTP e persistência JPA
│   └── resources/
│       ├── application.properties
│       └── prompts/           # Prompt de sistema do assistente financeiro
└── test/
    ├── java/                  # Testes da aplicação e integrações com IA
    └── resources/audio/       # Áudios usados nos testes de transcrição
```

## Pontos de atenção identificados na revisão

- A descrição da ferramenta de IA indica valores em centavos, mas `TransactionOutput` não converte centavos para reais. Assim, um valor de `2590` centavos pode ser exposto como `2590.0`, em vez do valor monetário esperado de `25.90`.
- O health check do MySQL em `docker-compose.yaml` contém o argumento `uapp`, que não configura corretamente o usuário do `mysqladmin`. Isso pode deixar o container marcado como não saudável e interferir na inicialização; revise o comando para passar as opções de usuário e senha no formato aceito pelo `mysqladmin`.
- Os testes cobrem principalmente o carregamento do contexto e integrações externas com IA. Ainda faltam testes automatizados para os casos de uso, controllers e persistência sem dependência da OpenAI.

## Persistência e configuração

O Hibernate está configurado com `spring.jpa.hibernate.ddl-auto=update`, apropriado para experimentação local, mas não substitui migrações versionadas em um ambiente real. O MySQL local usa as credenciais de desenvolvimento declaradas em `docker-compose.yaml`; altere-as e use configuração segura antes de qualquer implantação.
