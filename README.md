# JJ Rota

Painel administrativo da **JJ Publicidade** (carro de som, Areial-PB), feito no Projeto Integrador 2026.3 da UNIFACISA (prof. Jeremias Araújo).

Pelo JJ Rota, o dono da empresa cadastra clientes, agenda os serviços sem conflito de horário e calcula o preço pela tabela real. Também registra as saídas do carro com localização, gera os fechamentos com a descrição da NFS-e pronta e manda para o cliente um **link de comprovante**, que abre no celular sem precisar de login.

- **Sistema no ar:** https://jj-rota.vercel.app
- **API (backend):** https://jj-rota.onrender.com
- **Autor:** Fellype Gabriel Agripino dos Santos — ADS, UNIFACISA

---

## Funcionalidades

| Módulo | O que faz |
|---|---|
| Login | Acesso restrito ao administrador (e-mail e senha guardados em variáveis de ambiente do servidor) |
| Clientes | Cadastro, edição, busca, inativação (não apaga, mantém histórico); bloqueia CPF/CNPJ repetido; botão para enviar o link do comprovante pelo WhatsApp |
| Agenda | Serviços do dia com total de horas e valor; navegação entre dias; iniciar/finalizar saída com GPS |
| Novo pedido | Agendamento com bloqueio de conflito de horário (1 carro); preço cheio R$ 60/h e pacote aplicado com um clique quando o cliente negocia |
| Fechamentos | Junta serviços de um cliente, aplica desconto, gera a descrição da NFS-e, registra pagamento (PIX, transferência, dinheiro); pendente pode ser excluído, pago não |
| Comprovante do cliente | Página pública `/c/{token}` com serviços, horas cumpridas e mapa das saídas; não mostra valores |
| Tema | Modo claro e escuro |

## Tecnologias

- **Backend:** Java 21, Spring Boot 4, Spring Data MongoDB, Maven, Docker
- **Frontend:** Angular 21 (componentes standalone, signals), SCSS, Leaflet + OpenStreetMap
- **Banco:** MongoDB (local no desenvolvimento; MongoDB Atlas M0 em produção)
- **Hospedagem:** Render (backend), Vercel (frontend), MongoDB Atlas (banco)

## Estrutura do repositório

```
jj-rota/
├── backend/            API Spring Boot (Eclipse)
│   ├── src/main/java/.../controller   endpoints REST
│   ├── src/main/java/.../service      regras de negócio
│   ├── src/main/java/.../repository   acesso ao MongoDB
│   ├── src/main/java/.../model        entidades e enums
│   ├── src/main/java/.../config       CORS, login (AuthInterceptor), upload
│   └── Dockerfile
├── frontend/           Angular (VS Code)
│   ├── src/app/pages      telas (login, agenda, novo-pedido, clientes, fechamentos, comprovante)
│   ├── src/app/layout     menu lateral (shell)
│   ├── src/app/services   api.ts, tema, auth-guard, auth-interceptor
│   └── vercel.json
├── TestCasePlan.md     plano e registro dos casos de teste
└── README.md
```

---

## Instalação (rodar no computador)

### Pré-requisitos

- Java 21 (JDK) e Maven (ou Eclipse com Maven)
- Node.js 24 e Angular CLI 21 (`npm install -g @angular/cli`)
- MongoDB Community rodando em `localhost:27017` (o MongoDB Compass ajuda a ver os dados)
- Git

### 1. Clonar

```bash
git clone https://github.com/fellypeagripino/jj-rota.git
cd jj-rota
```

### 2. Backend

Pelo **Eclipse**: File → Import → Existing Maven Projects → pasta `backend`. Depois clique com o botão direito no projeto → Run As → Spring Boot App.

Pelo **terminal**:

```bash
cd backend
mvn spring-boot:run
```

A API sobe em `http://localhost:8080` e usa o banco local `jjrota`.

### 3. Frontend

```bash
cd frontend
npm install
ng serve
```

Abra `http://localhost:4200`.

**Login local padrão:** `admin@jjrota.com` / `jjrota123`. Ele vale **só no computador**. Em produção o login é definido pelas variáveis de ambiente (veja abaixo).

---

## Configuração

O backend lê estas variáveis de ambiente. Se uma não existir, usa o valor padrão de desenvolvimento.

| Variável | Para que serve | Padrão (só local) |
|---|---|---|
| `MONGODB_URI` | Endereço do banco | `mongodb://localhost:27017/jjrota` |
| `ADMIN_EMAIL` | E-mail do administrador | `admin@jjrota.com` |
| `ADMIN_SENHA` | Senha do administrador | `jjrota123` |
| `PORT` | Porta do servidor (o Render informa sozinho) | `8080` |

> **Segurança:** senhas, endereço do banco e tokens **nunca** vão para o código nem para o GitHub. Em produção eles ficam só nas variáveis de ambiente do Render.

O frontend escolhe a API sozinho, em `services/api.ts`: em `localhost` usa `http://localhost:8080/api`; na internet usa `https://jj-rota.onrender.com/api`.

O CORS (`config/CorsConfig.java`) libera `http://localhost:4200` e `https://*.vercel.app`.

---

## Execução em produção (deploy)

1. **Banco – MongoDB Atlas:** cluster M0 gratuito (São Paulo), usuário do banco e Network Access `0.0.0.0/0` para o Render conseguir conectar. A connection string termina com `/jjrota` antes do `?`.
2. **Backend – Render:** Web Service do tipo Docker, branch `main`, Root Directory `backend/`, plano Free. Configure as variáveis `MONGODB_URI`, `ADMIN_EMAIL` e `ADMIN_SENHA`. O `Dockerfile` compila com Maven e roda o `.jar` em Java 21.
3. **Frontend – Vercel:** Root Directory `frontend`, preset Angular, Output Directory `dist/frontend/browser`. O `vercel.json` manda todas as rotas para o `index.html`, para o Angular e o link `/c/{token}` funcionarem.

Cada `git push` na `main` atualiza o Render e a Vercel automaticamente.

> No plano gratuito o Render **dorme** depois de um tempo sem uso. O primeiro acesso pode levar cerca de 50 segundos. A tela de login avisa "Servidor iniciando" e o botão Salvar trava enquanto espera, para não duplicar cadastro.

---

## Manutenção

- **Commits:** seguir Conventional Commits (`feat:`, `fix:`, `chore:`, `docs:`).
- **Ver erros em produção:** Render → serviço `jj-rota` → **Logs**. O tratador de erros devolve mensagem limpa ao usuário e imprime o detalhe no log.
- **Trocar a senha do administrador:** Render → Environment → editar `ADMIN_SENHA` → salvar (o serviço reinicia). Depois disso todos precisam entrar de novo.
- **Trocar a senha do banco:** Atlas → Database Access → editar o usuário → nova senha. Depois atualize `MONGODB_URI` no Render.
- **Backup dos dados:** pelo MongoDB Compass (exportar coleções) ou pelo próprio Atlas.
- **Dependências:** atualizar com cuidado. Não usar `npm audit fix --force` sem testar, porque pode quebrar a versão do Angular.
- **Testes:** os casos de teste e os defeitos encontrados estão em [`TestCasePlan.md`](TestCasePlan.md).

## Próximas versões

- Rastreamento ao vivo do carro durante a saída (rota, km, tempo) pelo GPS do celular
- Fotos e vídeo da saída no comprovante do cliente (o upload de vídeo já existe no backend)
- Aviso automático ao cliente por WhatsApp/SMS (APIBrasil) e lembrete dos serviços do dia seguinte
- Pagamento parcial, estorno de pagamento e botão de chave Pix
- Avaliação com estrelas e link para o Google
- Recuperação de senha por e-mail
