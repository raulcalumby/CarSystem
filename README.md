<div align="center">

# 🚗 CarSystem

### Sistema Integrado de Atendimento e Execução de Serviços para oficinas mecânicas

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.2-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-17-4169E1?style=for-the-badge&logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?style=for-the-badge&logo=docker&logoColor=white)
![Status](https://img.shields.io/badge/Status-Em_desenvolvimento-F59E0B?style=for-the-badge)

**Tech Challenge · Fase 1 · POS TECH · SOAT (Software Architecture)**

[Sobre](#-sobre-o-projeto) •
[Instalação](#-instalação-e-execução) •
[API](#-api) •
[Testes](#-testes) •
[Arquitetura](#-arquitetura) •
[Status](#-status-do-mvp)

</div>

---

## 📖 Sobre o projeto

Uma oficina mecânica de médio porte controla atendimento, diagnóstico, execução e entrega dos veículos com anotações manuais e planilhas. O resultado são erros de priorização, falhas no controle de peças, dificuldade para acompanhar os serviços, perda de histórico e lentidão nos orçamentos.

### 🎯 Objetivo

Desenvolver a primeira versão (MVP) do back-end da oficina, com foco na gestão de **ordens de serviço, clientes e peças**, aplicando Domain-Driven Design (DDD) e boas práticas de qualidade e segurança.

### 💡 Solução

O CarSystem é uma API REST monolítica, organizada em camadas. Hoje ela já permite:

- 🔧 **Gerenciar serviços**, com preço e tempo estimado de execução;
- 📦 **Gerenciar peças e insumos**, com preço e estoque mínimo;
- 📊 **Controlar o estoque**, com entradas, saídas, histórico e filtro de estoque baixo.

As demais funcionalidades previstas estão em [Status do MVP](#-status-do-mvp).

---

## 🛠 Tecnologias

| Tecnologia | Uso |
|---|---|
| **Java 21** | Linguagem |
| **Spring Boot 4.2** | Web, Data JPA e Validation |
| **PostgreSQL 17** | Banco de dados |
| **Flyway** | Versionamento do schema |
| **Maven** | Build e dependências |
| **Docker e Docker Compose** | Ambiente completo |
| **springdoc-openapi** | Swagger UI e documentação OpenAPI |
| **JUnit 6, Mockito e H2** | Testes automatizados |
| **JaCoCo** | Relatório de cobertura |

---

## 🚀 Instalação e execução

### Pré-requisitos

| Forma de execução | O que instalar |
|---|---|
| 🐳 **Docker** (recomendada) | [Git](https://git-scm.com/downloads) e [Docker](https://docs.docker.com/get-docker/) com Docker Compose |
| 💻 **Local** | Os itens acima, [JDK 21](https://adoptium.net/temurin/releases/?version=21) e [Maven 3.9+](https://maven.apache.org/download.cgi) |

### 1. Clone o repositório

```bash
git clone https://github.com/raulcalumby/CarSystem.git
cd CarSystem
```

### 2. Suba a aplicação

#### 🐳 Opção A: tudo com Docker

```bash
docker compose up --build -d
```

Esse comando compila a aplicação e sobe a API e o banco. As tabelas são criadas automaticamente pelo Flyway.

#### 💻 Opção B: API local e banco no Docker

```bash
docker compose up -d postgres
mvn spring-boot:run
```

### 3. Confira se está no ar

```bash
curl http://localhost:8080/api/servicos
```

Em uma instalação nova, a resposta traz a lista vazia: `"content": []`. 🎉

| Recurso | Endereço |
|---|---|
| API | `http://localhost:8080` |
| Swagger UI | [`http://localhost:8080/swagger-ui.html`](http://localhost:8080/swagger-ui.html) |
| PostgreSQL | `localhost:5433` (banco, usuário e senha: `carsystem`) |

> [!WARNING]
> As credenciais do banco servem apenas para desenvolvimento local. Não as use em produção.

### Comandos úteis

| Comando | O que faz |
|---|---|
| `docker compose logs -f app` | Acompanha os logs da API |
| `docker compose down` | Para o ambiente e mantém os dados |
| `docker compose down -v` | Para o ambiente e **apaga os dados do banco** |

<details>
<summary><b>⚙️ Variáveis de ambiente</b></summary>

<br>

| Variável | Valor padrão |
|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5433/carsystem` |
| `DB_USERNAME` | `carsystem` |
| `DB_PASSWORD` | `carsystem` |

</details>

<details>
<summary><b>🩹 Problemas comuns</b></summary>

<br>

- **Porta 8080 em uso:** pare o outro programa. Na opção B, também é possível trocar a porta com `mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8081`.
- **Porta 5433 em uso:** altere `5433:5432` no `docker-compose.yml`. Na opção B, ajuste também a `DB_URL`.
- **Conexão com o banco recusada:** use `docker compose ps` e espere o `postgres` aparecer como `healthy`.
- **Erro de versão do Java:** `java -version` e `mvn -version` devem indicar o Java 21.

</details>

---

## 🔌 API

### Serviços

| Método | Rota | Descrição |
|---|---|---|
| `GET` | `/api/servicos` | Lista serviços. Filtros: `ativo`, `nome` |
| `GET` | `/api/servicos/{id}` | Detalha um serviço |
| `POST` | `/api/servicos` | Cadastra um serviço |
| `PUT` | `/api/servicos/{id}` | Atualiza um serviço |
| `DELETE` | `/api/servicos/{id}` | Desativa um serviço |

### Peças, insumos e estoque

| Método | Rota | Descrição |
|---|---|---|
| `GET` | `/api/pecas-insumos` | Lista itens. Filtros: `ativo`, `tipo` (`PECA` ou `INSUMO`), `estoqueBaixo` |
| `GET` | `/api/pecas-insumos/{id}` | Detalha um item e o saldo |
| `POST` | `/api/pecas-insumos` | Cadastra um item com saldo zero |
| `PUT` | `/api/pecas-insumos/{id}` | Atualiza um item |
| `DELETE` | `/api/pecas-insumos/{id}` | Desativa um item |
| `GET` | `/api/pecas-insumos/{id}/movimentacoes` | Mostra o histórico de estoque, do mais recente ao mais antigo |
| `POST` | `/api/pecas-insumos/{id}/movimentacoes` | Registra `ENTRADA` ou `SAIDA` |

> [!NOTE]
> O `DELETE` não apaga o registro, apenas o marca como inativo. Para listar os inativos, use `?ativo=false`.

As listagens são paginadas. Os itens vêm em `content` e os totais em `page`:

| Parâmetro | Padrão | Exemplo |
|---|---|---|
| `page` | `0` (primeira página) | `?page=1` |
| `size` | `20` (máximo de `100`) | `?size=50` |

### Exemplos

Os comandos abaixo usam a sintaxe do Bash. No Windows, execute-os no Git Bash ou no WSL.

**Cadastrar um serviço**

```bash
curl -X POST http://localhost:8080/api/servicos \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Troca de óleo",
    "descricao": "Troca de óleo do motor e filtro",
    "preco": 150.00,
    "tempoEstimadoMinutos": 45
  }'
```

**Cadastrar um insumo**

```bash
curl -X POST http://localhost:8080/api/pecas-insumos \
  -H "Content-Type: application/json" \
  -d '{
    "codigo": "OLEO-5W30",
    "nome": "Óleo 5W30 1L",
    "tipo": "INSUMO",
    "precoUnitario": 39.90,
    "estoqueMinimo": 10
  }'
```

**Dar entrada no estoque** (troque `1` pelo `id` retornado no cadastro)

```bash
curl -X POST http://localhost:8080/api/pecas-insumos/1/movimentacoes \
  -H "Content-Type: application/json" \
  -d '{
    "tipo": "ENTRADA",
    "quantidade": 50,
    "motivo": "Compra do fornecedor"
  }'
```

### Erros

Os erros tratados pela API seguem o formato `ProblemDetail`:

| Código | Quando acontece |
|---|---|
| `400` | Dados inválidos |
| `404` | Registro não encontrado |
| `409` | Nome ou código duplicado, ou alteração simultânea |
| `422` | Regra de negócio violada, como saldo insuficiente |

### Swagger e autenticação

Com a aplicação no ar, a documentação interativa permite consultar e testar todos os endpoints pelo navegador:

| Recurso | Endereço |
|---|---|
| Swagger UI | [`http://localhost:8080/swagger-ui.html`](http://localhost:8080/swagger-ui.html) |
| OpenAPI (JSON) | [`http://localhost:8080/v3/api-docs`](http://localhost:8080/v3/api-docs) |

A **autenticação JWT** ainda não foi implementada. No momento, os endpoints são abertos e não exigem usuário nem token.

---

## 🧪 Testes

```bash
mvn clean test
```

Os testes usam o H2 em memória, portanto **não é preciso subir o Docker**. A suíte cobre as regras de serviços, peças e estoque, os endpoints e a gravação de cada CRUD no banco.

O mesmo comando gera o relatório de cobertura do JaCoCo. Para vê-lo, abra no navegador o arquivo `target/site/jacoco/index.html`.

A meta da fase é ter no mínimo **80% de cobertura** nos domínios críticos.

---

## 🏛 Arquitetura

O projeto é um **monólito em camadas**:

```mermaid
flowchart LR
    C([Cliente HTTP]) --> CT[Controller<br/>rotas e validação]
    CT --> S[Service<br/>regras e transações]
    S --> R[Repository<br/>acesso a dados]
    R --> DB[(PostgreSQL)]
```

### Diagramas C4 (nível 3)

Os diagramas representam a arquitetura planejada e incluem componentes ainda não implementados.

| Módulo | Diagrama |
|---|---|
| Serviços | [Abrir](docs/arquitetura/c4-nivel-3-crud-servicos.png) |
| Peças e insumos | [Abrir](docs/arquitetura/c4-nivel-3-crud-pecas-insumos.png) |
| Veículos | [Abrir](docs/arquitetura/c4-nivel-3-crud-veiculos.png) |
| Ordem de serviço | [Abrir](docs/arquitetura/c4-nivel-3-crud-ordem-servico.png) |

### 🐘 Por que PostgreSQL?

- **Dados relacionados:** clientes, veículos, ordens, serviços e peças têm relações claras, que um banco relacional protege com chaves estrangeiras.
- **Transações ACID:** o saldo e o histórico de estoque são gravados juntos ou não são gravados.
- **Integridade:** restrições `UNIQUE` e `CHECK` impedem, por exemplo, códigos repetidos e saldo negativo.
- **Precisão:** o tipo `NUMERIC` evita erros de arredondamento em valores monetários.
- **Ecossistema:** é gratuito, de código aberto e bem integrado a Spring, Flyway e Docker.

### 📁 Estrutura de diretórios

```text
CarSystem/
├── docs/arquitetura/          # Diagramas C4
├── src/
│   ├── main/
│   │   ├── java/com/carsystem/
│   │   │   ├── config/        # Configuração do OpenAPI
│   │   │   ├── controller/    # Endpoints REST
│   │   │   ├── dto/           # Entrada e saída da API
│   │   │   ├── exception/     # Exceções e tratamento de erros
│   │   │   ├── model/         # Entidades do domínio
│   │   │   ├── repository/    # Acesso a dados
│   │   │   └── service/       # Regras de negócio
│   │   └── resources/
│   │       └── db/migration/  # Migrations do Flyway
│   └── test/                  # Testes automatizados
├── docker-compose.yml
├── Dockerfile
└── pom.xml
```

---

## 📌 Status do MVP

**Funcionalidades**

- [x] CRUD de serviços
- [x] CRUD de peças e insumos
- [x] Controle de estoque
- [ ] CRUD de clientes, com validação de CPF/CNPJ
- [ ] CRUD de veículos, com validação de placa
- [ ] Criação, listagem e detalhamento de ordens de serviço
- [ ] Orçamento automático, com aprovação ou rejeição
- [ ] Consulta do andamento da OS pelo cliente
- [ ] Tempo médio de execução dos serviços

**Qualidade, segurança e documentação**

- [x] Dockerfile e Docker Compose
- [x] Testes dos módulos implementados, com relatório de cobertura
- [x] Swagger/OpenAPI
- [ ] Autenticação JWT nas APIs administrativas
- [ ] Análise de vulnerabilidades
- [ ] Documentação DDD e Event Storming

**Fluxo previsto da ordem de serviço**

```mermaid
flowchart LR
    A[Recebida] --> B[Em diagnóstico] --> C[Aguardando aprovação] --> D[Em execução] --> E[Finalizada] --> F[Entregue]
```

---

## 📚 Entregáveis

| Entregável | Link |
|---|---|
| Documentação DDD | _A publicar_ |
| Vídeo da entrega | _A publicar_ |

## 👥 Equipe

| Integrante | GitHub |
|---|---|
| Raul Mota | [@raulcalumby](https://github.com/raulcalumby) |
| Marcio Filho | [@mlsfilho](https://github.com/mlsfilho) |

---

<div align="center">

Projeto acadêmico desenvolvido para o **Tech Challenge da POS TECH**.

</div>
