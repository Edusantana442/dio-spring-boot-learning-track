# API de Orçamento Financeiro com IA e Comandos de Voz

## Sobre o projeto

Este projeto faz parte do módulo final da formação Java e Spring Boot da DIO.

A aplicação é uma API de gerenciamento de transações financeiras que utiliza inteligência artificial local para interpretar comandos de texto e voz, registrar despesas e consultar transações por categoria.

A integração com IA é realizada localmente, utilizando Ollama, sem necessidade de contratar APIs pagas.

## Funcionalidades

- Cadastro e consulta de transações financeiras.
- Processamento de comandos em linguagem natural.
- Integração com ferramentas da aplicação por meio de Spring AI Tool Calling.
- Transcrição de áudio para texto com Whisper.cpp.
- Conversão de respostas em áudio com Piper.
- Persistência dos dados em MySQL.
- Processamento local de inteligência artificial.

## Tecnologias utilizadas

- Java 26
- Spring Boot 4.0.5
- Spring AI 2.0.0-M4
- Gradle 9.4.1
- Ollama com modelo Llama 3.2
- Whisper.cpp para reconhecimento de voz
- Piper para síntese de voz
- Python 3.13
- MySQL 9.6
- Docker Compose

## Arquitetura

O projeto mantém uma arquitetura em camadas, separando as responsabilidades:

- `domain`: entidades, categorias e contratos do domínio.
- `application`: casos de uso responsáveis pelas operações da aplicação.
- `infrastructure`: controladores REST, persistência, integração com IA e processamento de áudio.

Os casos de uso são reutilizados tanto pelos endpoints REST quanto pelas ferramentas disponibilizadas ao modelo de IA.

## Fluxo de processamento por voz

1. O usuário envia um arquivo de áudio.
2. O Whisper.cpp realiza a transcrição para texto.
3. O Ollama interpreta a solicitação.
4. O Spring AI disponibiliza ferramentas para executar os casos de uso.
5. A aplicação registra ou consulta as transações no MySQL.
6. O Piper transforma a resposta em áudio WAV.

## Configuração do ambiente

### Pré-requisitos

Antes de executar o projeto, é necessário ter:

- Java 26 instalado.
- Docker Desktop instalado e em execução.
- Ollama instalado.
- Modelo `llama3.2` disponível no Ollama.
- Python instalado para executar o Piper.
- Binário e modelo do Whisper.cpp.
- Modelo de voz do Piper em português brasileiro.

### 1. Preparar o Ollama

Com o Ollama instalado, baixe o modelo utilizado:

```powershell
ollama pull llama3.2
```

Verifique se o modelo está disponível:

```powershell
ollama list
```

O serviço do Ollama precisa estar em execução para a aplicação utilizar o modelo.

### 2. Preparar os arquivos de áudio

Os arquivos externos de reconhecimento e síntese de voz não são versionados no Git devido ao tamanho.

O Whisper.cpp deve estar disponível nos seguintes caminhos:

```text
tools/whisper/whisper-cli.exe
tools/whisper/ggml-base.bin
```

O Piper utiliza o ambiente Python local:

```text
.venv-piper/Scripts/python.exe
```

O modelo de voz deve estar disponível em:

```text
tools/piper/pt_BR-faber-medium.onnx
tools/piper/pt_BR-faber-medium.onnx.json
```

É necessário obter os respectivos binários, modelos e arquivos de voz separadamente, seguindo as instruções dos projetos oficiais.

### 3. Iniciar o banco de dados

Na pasta `05-spring-ai`, execute:

```powershell
docker compose up -d
```

O banco MySQL será disponibilizado na porta `3307`.

Configurações utilizadas no ambiente de desenvolvimento:

- Banco: `transaction`
- Usuário: `app`
- Senha: `app`

### 4. Executar a aplicação

Ainda na pasta `05-spring-ai`, execute:

```powershell
.\gradlew.bat bootRun
```

A API será disponibilizada em:

```text
http://localhost:8080
```

### 5. Executar os testes

```powershell
.\gradlew.bat test
```

## Endpoints principais

| Método | Endpoint | Descrição |
|---|---|---|
| POST | `/transactions` | Cadastra uma transação |
| GET | `/transactions/{category}` | Consulta transações por categoria |
| POST | `/transactions/ai/chat` | Processa comandos com IA |
| POST | `/transactions/ai/transcribe` | Transcreve áudio para texto |
| POST | `/transactions/ai/voice` | Processa áudio e retorna texto |
| POST | `/transactions/ai/voice/audio` | Processa áudio e retorna resposta em WAV |

Os endpoints de áudio recebem arquivos por meio de requisições `multipart/form-data`, utilizando o campo `file`.

Categorias disponíveis:

- `GROCERIES`
- `PHARMA`
- `AUTO`

## Exemplo de requisição de áudio

No PowerShell, substitua o caminho pelo arquivo de áudio desejado:

```powershell
curl.exe -X POST "http://localhost:8080/transactions/ai/voice/audio" -F "file=@C:\caminho\para\audio.mp3" --output resposta.wav
```

A resposta será salva no arquivo `resposta.wav`.

## Observações

- A inteligência artificial é executada localmente por meio do Ollama.
- Não é necessária uma chave de API da OpenAI.
- O desempenho da transcrição depende do hardware disponível e do modelo utilizado.
- Os binários e modelos de áudio são mantidos localmente e não fazem parte do repositório.

## Documentação

- [Spring AI](https://docs.spring.io/spring-ai/reference/index.html)
- [Spring AI ChatClient](https://docs.spring.io/spring-ai/reference/api/chatclient.html)
- [Spring AI Tool Calling](https://docs.spring.io/spring-ai/reference/api/tools.html)
- [Ollama](https://ollama.com/)
- [Whisper.cpp](https://github.com/ggml-org/whisper.cpp)
- [Piper](https://github.com/OHF-Voice/piper1-gpl)

## Referências de arquitetura

Os conceitos gerais utilizados nesta formação estão documentados no README principal:

- [DDD e arquitetura em camadas](../README.md#ddd-layered-architecture)
- [Classes e Records](../README.md#java-class-vs-java-record-in-domain-modeling)
- [Identificadores tipados](../README.md#strong-typed-identifiers)
- [Repository Pattern](../README.md#repository-pattern)
- [Casos de uso e Clean Architecture](../README.md#use-cases-and-clean-architecture)
- [Docker Compose](../README.md#docker-compose-support-in-development)

## O que aprendi

Durante o desenvolvimento deste projeto, pude aprofundar meus conhecimentos em Java e Spring Boot, especialmente na construção de APIs REST e na organização de aplicações em camadas.

Também aprendi a integrar inteligência artificial utilizando Spring AI, implementar Tool Calling para executar operações reais da aplicação e trabalhar com persistência de dados utilizando MySQL.

Como evolução do projeto, implementei uma solução de IA local com Ollama, além de recursos de transcrição e síntese de voz utilizando Whisper.cpp e Piper.

Esse desafio contribuiu para meu aprendizado sobre integração entre diferentes tecnologias, resolução de problemas e desenvolvimento de aplicações mais completas.