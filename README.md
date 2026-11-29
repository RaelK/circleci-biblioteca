# BiblioTech

[![CircleCI](https://dl.circleci.com/status-badge/img/gh/RaelK/circleci-biblioteca/tree/main.svg?style=shield)](https://dl.circleci.com/status-badge/redirect/gh/RaelK/circleci-biblioteca/tree/main)

API REST de gestão de biblioteca (livros, usuários, empréstimos e devoluções), em Java 21 e Spring Boot.
Projeto do Trabalho Prático de Gerência de Configuração e Evolução de Software.

## Como executar

```bash
./mvnw spring-boot:run
```

Health check: http://localhost:8080/actuator/health

## Endpoints

| Método | Rota | Descrição |
|---|---|---|
| GET / POST | /api/livros | Listar / cadastrar livros |
| GET / PUT / DELETE | /api/livros/{id} | Buscar / atualizar / remover livro |
| GET / POST | /api/usuarios | Listar / cadastrar usuários |
| GET / DELETE | /api/usuarios/{id} | Buscar / remover usuário |
| POST | /api/emprestimos | Realizar empréstimo `{ "usuarioId": 1, "livroId": 1 }` |
| POST | /api/emprestimos/{id}/devolucao | Registrar devolução (calcula multa) |
| GET | /api/emprestimos?usuarioId=1 | Empréstimos de um usuário |
| GET | /api/emprestimos/atrasados | Empréstimos em atraso |

## Regras de negócio

- Prazo de devolução: 14 dias
- Limite de 3 empréstimos ativos por usuário
- Multa de R$ 2,00 por dia de atraso
- Não é possível emprestar um livro sem exemplares disponíveis

## Fluxo de trabalho (Gerência de Configuração)

- `main` protegida: alterações só por Pull Request, com 1 aprovação e pipeline verde
- Branches: `feature/<issue>-<descricao>`, `fix/<issue>-<descricao>`, `hotfix/<descricao>`
- Commits: Conventional Commits (`feat:`, `fix:`, `test:`, `docs:`, `ci:`, `chore:`) com o número da Issue
- Versões: SemVer (`v1.0.0`); baselines: `BL<n>_<marco>_<AAAA-MM-DD>`

## Executar com Docker

```bash
docker run -p 8080:8080 raelk20/circleci-biblioteca:latest
```
