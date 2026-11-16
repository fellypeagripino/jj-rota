# JJ Rota

Sistema web para **gestão e comprovação de serviços de carro de som** da JJ Publicidade (Areial – PB).

O JJ Rota acompanha o ciclo completo de um serviço de publicidade sonora:

**Registrar** pedido → **Executar** a saída (início e fim com localização) → **Comprovar** com vídeo e link para o cliente → **Cobrar** com fechamento, descrição da NFS-e e controle de pagamento.

> Projeto Integrador 2026.3 · Análise e Desenvolvimento de Sistemas · Centro Universitário UNIFACISA
> Aluno: Fellype Gabriel Agripino dos Santos · Prof. Jeremias

---

## Status do projeto

| Etapa | Situação |
|---|---|
| Macro Entrega 1: Concepção e Requisitos | ✅ Concluída ([docs/entrega-1](docs/entrega-1)) |
| Macro Entrega 2: Arquitetura, Modelagem e Protótipos | 🟡 Em andamento ([docs/entrega-2](docs/entrega-2)) |
| Implementação do MVP | ⏳ Planejada |

---

## Tecnologias

| Camada | Tecnologia | Uso |
|---|---|---|
| Frontend | **Angular** (TypeScript) | Interface web responsiva (prioridade para celular) |
| Backend | **Java 17+ · Spring Boot 3** | API REST em camadas |
| Segurança | **Spring Security · JWT · BCrypt** | Login do administrador e senhas criptografadas |
| Banco de dados | **MongoDB** (Spring Data MongoDB) | Armazenamento dos dados |
| Vídeos | Disco do servidor (MVP) via `StorageService` | Comprovantes em vídeo (expiram em 90 dias) |
| Relatórios | Biblioteca de PDF para Java (ex.: OpenPDF) | Relatório mensal por cliente |
| Integração | Link `wa.me` do WhatsApp | Envio do comprovante ao cliente (sem custo) |
| Versionamento | Git + GitHub | Código e documentação |

---

## Estrutura do repositório

```
jj-rota/
├── backend/          # API REST em Spring Boot (ver backend/README.md)
├── frontend/         # Aplicação Angular (ver frontend/README.md)
├── docs/
│   ├── entrega-1/    # Visão, Requisitos, Histórias, Backlog, Plano de IA
│   ├── entrega-2/    # Arquitetura, Diagramas, Modelo de Dados, Protótipos, Estrutura Técnica
│   ├── diagramas/    # Imagens e fontes editáveis (.drawio / .svg)
│   └── prototipos/   # Telas do protótipo
├── .gitignore
└── README.md
```

---

## Padrões de desenvolvimento

### Branches (Git Flow simplificado)

| Branch | Uso |
|---|---|
| `main` | Versão estável, entregue ao professor |
| `develop` | Integração do que está sendo desenvolvido |
| `feature/<nome>` | Uma funcionalidade por branch. Ex.: `feature/cadastro-clientes` |
| `fix/<nome>` | Correção de erro. Ex.: `fix/conflito-horario` |

Fluxo: `feature/*` → *pull request* → `develop` → (ao fechar uma entrega) → `main`.

### Mensagens de commit (Conventional Commits)

```
feat: cadastro de clientes
fix: corrige cálculo de horas cumpridas
docs: adiciona diagrama de classes
refactor: separa regra de preço em PrecoService
test: testes do bloqueio de conflito de horário
```

### Código

- Nomes de classes, atributos e endpoints em **português**, sem acento (`Servico`, `horasContratadas`).
- Classes em `PascalCase`, atributos e métodos em `camelCase`, constantes em `UPPER_SNAKE_CASE`.
- Backend em camadas: `controller` → `service` → `repository`. Regras de negócio **somente** na camada `service`.
- Endpoints REST no plural e com prefixo `/api` (ex.: `GET /api/clientes`).
- Dados sensíveis (senhas, chaves, strings de conexão) **nunca** no repositório: usar variáveis de ambiente.

---

## Como executar

> Instruções serão completadas na fase de implementação.

**Pré-requisitos:** Java 17+, Maven, Node.js LTS, Angular CLI e MongoDB (local ou Atlas).

```bash
# backend
cd backend
./mvnw spring-boot:run

# frontend
cd frontend
npm install
ng serve
```
