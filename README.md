# GPP - Gerenciador de Portfólio de Projetos

Sistema para gerenciar o portfólio de projetos de uma empresa, acompanhando o ciclo de vida completo de cada projeto.

## Tecnologias

- Java 21
- Spring Boot 3.4.5
- Spring Data JPA + Hibernate
- Spring Security (Basic Auth)
- PostgreSQL 16
- Liquibase (migrations)
- Springdoc OpenAPI / Swagger UI
- Docker + Docker Compose
- JaCoCo (cobertura de testes)

## Como executar

### 1. Subir o banco de dados e a API mockada

```bash
docker-compose up -d
```

Isso sobe:
- **PostgreSQL** na porta `5432` (banco `gpp_db`, usuário `gpp_user`, senha `gpp_pass`)
- **MockServer** na porta `8081` (simula a API externa de membros)

### 2. Executar a aplicação

```bash
./mvnw spring-boot:run
```

A aplicação sobe na porta `8080`.

### 3. Acessar o Swagger UI

```
http://localhost:8080/swagger-ui.html
```

Use as credenciais:
- **Admin** (leitura e escrita): `admin` / `admin123`
- **User** (somente leitura): `user` / `user123`

## Endpoints principais

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| POST | `/api/v1/members` | Criar membro via API externa |
| GET | `/api/v1/members` | Listar membros |
| GET | `/api/v1/members/{id}` | Buscar membro por ID |
| POST | `/api/v1/projects` | Criar projeto |
| GET | `/api/v1/projects` | Listar projetos (paginado + filtros) |
| GET | `/api/v1/projects/{id}` | Buscar projeto por ID |
| PUT | `/api/v1/projects/{id}` | Atualizar projeto |
| PATCH | `/api/v1/projects/{id}/status` | Atualizar status do projeto |
| DELETE | `/api/v1/projects/{id}` | Excluir projeto |
| POST | `/api/v1/projects/{id}/members/{memberId}` | Associar membro ao projeto |
| DELETE | `/api/v1/projects/{id}/members/{memberId}` | Remover membro do projeto |
| GET | `/api/v1/reports/portfolio` | Relatório resumido do portfólio |

## Filtros disponíveis na listagem de projetos

- `name` — filtro parcial por nome
- `status` — filtro por status (ex: `EM_ANALISE`, `EM_ANDAMENTO`)
- `startDateFrom` / `startDateTo` — intervalo de data de início
- `managerId` — filtro por gerente
- Paginação: `page`, `size`, `sort`

## Status dos projetos

Sequência obrigatória:
```
EM_ANALISE → ANALISE_REALIZADA → ANALISE_APROVADA → INICIADO → PLANEJADO → EM_ANDAMENTO → ENCERRADO
```
`CANCELADO` pode ser aplicado a qualquer momento (exceto de CANCELADO para outro status).

## Classificação de risco (calculada dinamicamente)

| Nível | Critério |
|-------|----------|
| BAIXO | Orçamento ≤ R$ 100.000 **e** prazo ≤ 3 meses |
| MEDIO | Orçamento entre R$ 100.001 e R$ 500.000 **ou** prazo entre 3 e 6 meses |
| ALTO | Orçamento > R$ 500.000 **ou** prazo > 6 meses |

## Executar testes

```bash
./mvnw test
```

Relatório de cobertura gerado em: `target/site/jacoco/index.html`
