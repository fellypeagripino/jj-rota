# Plano e Casos de Teste — JJ Rota

**Projeto Integrador 2026.3 · UNIFACISA · Prof. Jeremias Araújo**
**Aluno:** Fellype Gabriel Agripino dos Santos
**Sistema:** JJ Rota — gestão do carro de som da JJ Publicidade (Areial-PB)

---

## 1. Objetivo

Verificar se as funcionalidades do JJ Rota atendem aos requisitos e às regras de negócio definidas nas Macro Entregas 1 e 2, registrando os defeitos encontrados durante o desenvolvimento e as correções aplicadas.

## 2. Escopo

| Módulo | O que é testado |
|---|---|
| Clientes | Cadastro, edição, inativação, validações e CPF/CNPJ duplicado |
| Serviços (pedidos) | Agendamento, conflito de horário (RN01) e regra de preço (RN05) |
| Saídas | Iniciar e finalizar saída com localização (GPS), saída duplicada |
| Comprovante público | Link do cliente por token, proteção de dados (LGPD) e mapa |
| Fechamentos | Geração, descrição da NFS-e, cobrança duplicada, pagamento e exclusão |
| Vídeo de comprovação | Upload de MP4, limite de tamanho |
| Interface (Angular) | Telas, tema claro/escuro, envio do link pelo WhatsApp |
| Segurança | Login real com token, proteção da API e das telas, mensagens de erro sem stack trace |
| Produção (deploy) | Sistema no ar (Vercel + Render + MongoDB Atlas), servidor acordado, uso no celular |

**Fora do escopo nesta versão:** rastreamento ao vivo do carro (trajeto contínuo), aviso por SMS e recuperação de senha por e-mail — previstos para as próximas versões.

## 3. Estratégia e ambiente

- **Testes de API (backend):** manuais, com o **Postman**, chamando os endpoints em `http://localhost:8080/api`.
- **Testes de interface (frontend):** manuais, no **Google Chrome**, em `http://localhost:4200`, inclusive no modo celular (F12 → Ctrl+Shift+M).
- **Banco de dados:** MongoDB local (banco `jjrota`), conferido pelo **MongoDB Compass**.
- **Produção:** frontend em `https://jj-rota.vercel.app`, API em `https://jj-rota.onrender.com` e banco no **MongoDB Atlas**; testes também no celular real.
- **Stack:** Java 21 + Spring Boot · Angular 21 · MongoDB.

**Critério de aprovação:** o resultado obtido é igual ao esperado (status HTTP e mensagem corretos, ou comportamento correto na tela).

**Legenda de status:** ✅ Passou · ❌ Falhou (defeito registrado na seção 5) · ⏳ A executar

---

## 4. Casos de teste

### 4.1 Clientes

| ID | Cenário | Entrada / Passos | Resultado esperado | Resultado obtido | Status |
|---|---|---|---|---|---|
| CT01 | Cadastrar cliente válido | `POST /api/clientes` com nome, telefone, tipo e cidade | 201 Created com o cliente e um `tokenAcesso` gerado | 201 Created | ✅ |
| CT02 | Cadastrar sem nome | `POST /api/clientes` sem o campo `nome` | 400 com `{"erro": "O nome é obrigatório"}` e **sem** stack trace | 400 com mensagem limpa (após correção do D01) | ✅ |
| CT03 | CPF/CNPJ duplicado | Cadastrar duas vezes o mesmo CNPJ | 409 "Já existe um cliente cadastrado com esse CPF/CNPJ" | 409 (após correção do D02) | ✅ |
| CT04 | Editar cliente | Tela Clientes → lápis → alterar telefone → Salvar | Dados atualizados na lista (PUT) | Atualizado | ✅ |
| CT05 | Inativar cliente | Tela Clientes → lixeira → confirmar | Cliente some da lista, mas continua no banco com `ativo: false` (histórico preservado) | Inativado (Loja Exemplo duplicada) | ✅ |
| CT06 | Buscar cliente | Digitar parte do nome ou da cidade na busca | Lista filtrada | Filtrou corretamente | ✅ |

### 4.2 Serviços e regras de negócio

| ID | Cenário | Entrada / Passos | Resultado esperado | Resultado obtido | Status |
|---|---|---|---|---|---|
| CT07 | Agendar serviço válido | 3h às 08:00 | 201 com valor R$ 180 (3 × R$ 60) | 201, valor 180 | ✅ |
| CT08 | **RN01** — conflito de horário | Agendar outro serviço às 09:00 no mesmo dia (sobrepõe o de 08:00–11:00) | 409 "Horário ocupado" (só existe 1 carro) | 409 "Horário ocupado" | ✅ |
| CT09 | Horário encostado | Agendar às 11:00, logo após o fim do anterior | 201 (não é conflito) | 201 | ✅ |
| CT10 | **RN05** — valor abaixo do mínimo | 4h por R$ 100 (R$ 25/h) | 400 "Para 4h o valor mínimo é R$ ..." | 400 com a mensagem | ✅ |
| CT11 | **RN05** — pacote | Novo pedido com 10h → "aplicar pacote" | Valor cai para R$ 45/h e o preço cheio aparece riscado | R$ 450, R$ 600 riscado | ✅ |
| CT12 | Pacote some ao mudar as horas | Aplicar pacote e depois clicar em "−" | Pacote é removido automaticamente | Removido | ✅ |
| CT13 | Horas fora do limite | Clicar em "−" com 1h ou em "+" com 30h | Botão desabilitado | Desabilitado | ✅ |
| CT14 | Agenda do dia | Selecionar um dia na faixa da semana | Lista os serviços, total de horas e valor previsto | Correto | ✅ |
| CT15 | F5 mantém o dia | Abrir o dia 23 e apertar F5 | Continua no dia 23 | Continuou (após correção do D09) | ✅ |

### 4.3 Saídas do carro (comprovação)

| ID | Cenário | Entrada / Passos | Resultado esperado | Resultado obtido | Status |
|---|---|---|---|---|---|
| CT16 | Iniciar saída com GPS | Agenda → "Iniciar saída" → permitir localização | Status "Na rua agora", hora e local de início gravados | Iniciada com localização | ✅ |
| CT17 | Iniciar saída sem GPS | Localização bloqueada no Windows | Saída registrada mesmo assim, aviso "(sem localização)" | Registrada sem localização | ✅ |
| CT18 | Iniciar saída duas vezes | `POST /api/servicos/{id}/saidas` com saída já em andamento | 409 | 409 | ✅ |
| CT19 | Finalizar saída | "Finalizar saída" | Hora e local de fim gravados; horas cumpridas calculadas | Finalizada, 0,13h cumpridas | ✅ |
| CT20 | Horas cumpridas | Conferir `horasCumpridas` | Número com no máximo 2 casas decimais | 0,13 (após correção do D05) | ✅ |

### 4.4 Comprovante público do cliente (link pelo WhatsApp)

| ID | Cenário | Entrada / Passos | Resultado esperado | Resultado obtido | Status |
|---|---|---|---|---|---|
| CT21 | Token válido | `GET /api/publico/{token}` | 200 com nome do cliente, serviços e saídas | 200 | ✅ |
| CT22 | Token inválido | Token alterado/inventado | 404 "Comprovante não encontrado" | 404 | ✅ |
| CT23 | **LGPD** — dados escondidos | Ver o JSON do comprovante | **Não** mostra valor em R$, ids internos nem solicitante | Só dados do comprovante | ✅ |
| CT24 | Página no celular | Abrir `/c/{token}` em modo celular | Página sem menu e sem login, legível no celular | Correto | ✅ |
| CT25 | Mapa das saídas | Abrir o comprovante de cliente com saída com localização | Mapa com ponto verde (início) e azul (fim) | Mapa exibido | ✅ |
| CT26 | Privacidade da localização | Comprovante do cliente A | Mostra só as saídas dos serviços do cliente A | Correto | ✅ |
| CT27 | Enviar link pelo WhatsApp | Clientes → balão → WhatsApp | Abre o WhatsApp com mensagem e link prontos | Mensagem montada | ✅ |

### 4.5 Fechamentos (cobrança)

| ID | Cenário | Entrada / Passos | Resultado esperado | Resultado obtido | Status |
|---|---|---|---|---|---|
| CT28 | Gerar fechamento | Cliente + 2 serviços + desconto R$ 30 | 201, total com desconto, status PENDENTE | 201 | ✅ |
| CT29 | Descrição da NFS-e | Gerar com serviços em dias diferentes | Texto com horas e datas: "...2 horas, nos dias 23/12/2026 (1h) e 24/12/2026 (1h)..." | Correto (após D07) | ✅ |
| CT30 | Cobrar serviço duas vezes | Gerar outro fechamento com os mesmos serviços | 409 "Um dos serviços já está em outro fechamento" | 409 (após D04) | ✅ |
| CT31 | Esconder serviços já cobrados | Tela de gerar fechamento | Serviços já cobrados não aparecem para marcar | Não aparecem | ✅ |
| CT32 | Registrar pagamento | Pendente → Registrar pagamento → PIX | Status PAGO, valor vai para "Recebido" | Pago via PIX | ✅ |
| CT33 | Excluir fechamento pendente | Pendente → Excluir → confirmar | Some da lista, "A receber" diminui e os serviços voltam a ficar livres | Correto | ✅ |
| CT34 | Excluir fechamento pago | `DELETE /api/fechamentos/{id}` de um fechamento PAGO | 409 "Fechamento pago não pode ser excluído" | — | ⏳ |
| CT35 | Plural e período | Card com 1 serviço | "1 serviço" e período "dezembro de 2026" | Correto (após D08) | ✅ |

### 4.6 Vídeo de comprovação

| ID | Cenário | Entrada / Passos | Resultado esperado | Resultado obtido | Status |
|---|---|---|---|---|---|
| CT36 | Upload de MP4 | `POST /api/servicos/{id}/saidas/1/video` com vídeo de 21,5 MB | 200, vídeo anexado à saída (validade de 90 dias) | 200 (após D06) | ✅ |
| CT37 | Vídeo acima do limite | Vídeo maior que 50 MB | 413 com mensagem clara | — | ⏳ |
| CT38 | Arquivo que não é MP4 | Enviar um `.jpg` | 400 recusando o formato | — | ⏳ |

### 4.7 Interface geral

| ID | Cenário | Entrada / Passos | Resultado esperado | Resultado obtido | Status |
|---|---|---|---|---|---|
| CT39 | Tema claro/escuro | Clicar no sol/lua do menu | Tema muda em todas as telas e é lembrado ao reabrir | Correto (após D10) | ✅ |
| CT40 | Backend desligado | Abrir a Agenda com o backend parado | Mensagem "Não foi possível carregar a agenda. O backend está rodando?" | Mensagem exibida | ✅ |
| CT41 | Rota inexistente | Acessar `/qualquer-coisa` | Redireciona para o login | Redirecionou | ✅ |

### 4.8 Login e segurança

| ID | Cenário | Entrada / Passos | Resultado esperado | Resultado obtido | Status |
|---|---|---|---|---|---|
| CT42 | Abrir tela interna sem login | Digitar `/agenda` na barra sem estar logado | Volta para a tela de login (guard) | Voltou para o login | ✅ |
| CT43 | Senha errada | E-mail certo + senha errada | Mensagem "E-mail ou senha inválidos" e continua no login | Mensagem exibida | ✅ |
| CT44 | Login de desenvolvimento em produção | `admin@jjrota.com` / senha padrão no site online | Recusado (em produção valem só `ADMIN_EMAIL`/`ADMIN_SENHA` do Render) | Recusado | ✅ |
| CT45 | Login correto em produção | E-mail e senha configurados no Render | Entra na Agenda | Entrou | ✅ |
| CT46 | API sem token | Chamar `/api/clientes` sem o cabeçalho `Authorization` | 401 "Faça login para continuar" | 401 (tela volta ao login) | ✅ |
| CT47 | Comprovante continua público | Abrir `/c/{token}` sem login | Abre normalmente (rota liberada) | Abriu | ✅ |
| CT48 | Sair | Clicar no ícone de sair | Token apagado e volta ao login | — | ⏳ |

### 4.9 Produção, celular e melhorias finais

| ID | Cenário | Entrada / Passos | Resultado esperado | Resultado obtido | Status |
|---|---|---|---|---|---|
| CT49 | Sistema no ar | Abrir `https://jj-rota.vercel.app` | Tela de login carregando e API respondendo | Correto | ✅ |
| CT50 | Clique duplo no Salvar | Cadastrar cliente clicando várias vezes rápido | Só **um** cliente cadastrado; botão mostra "Salvando…" | Só um cadastrado (após D17) | ✅ |
| CT51 | Servidor acordado | cron-job.org chamando `/api/publico/ping` a cada 10 min | Resposta rápida (~1 s), sem esperar o servidor ligar | 1,36 s (após D18) | ✅ |
| CT52 | Menu no celular | Abrir o sistema em tela de celular | Menu lateral vira barra de ícones embaixo | Correto | ✅ |
| CT53 | Status ao vivo no comprovante | Iniciar saída e abrir o comprovante do cliente | Faixa "O carro de som está rodando agora" com a hora de início | Exibido | ✅ |
| CT54 | Linha do tempo dos dias | Comprovante com 3 serviços | Dias em ordem, turno, horário e "Rodou das HH:mm às HH:mm" | Correto | ✅ |
| CT55 | Atalho para o comprovante | Clientes → ícone de olho | Abre o comprovante do cliente em outra aba | Abriu | ✅ |
| CT56 | Página "Em breve" | Abrir `/novidades` sem login | Página com as próximas versões | Exibida | ✅ |

---

## 5. Defeitos encontrados e correções

| ID | Defeito | Como foi encontrado | Correção | Reteste |
|---|---|---|---|---|
| D01 | Resposta de erro expunha o **stack trace** (vulnerabilidade) | Postman, cadastro sem nome | `TratadorDeErros` (`@RestControllerAdvice`) devolvendo só `{"erro": ...}` | CT02 ✅ |
| D02 | Sistema aceitava **cliente duplicado** com o mesmo CNPJ | Cadastro repetido da Loja Exemplo | `existsByCpfCnpj` + regra no `ClienteService` (409) | CT03 ✅ |
| D03 | NFS-e mostrava "9.0 horas" | Revisão do texto gerado | Formatação sem casas decimais quando o número é inteiro | ✅ |
| D04 | Erro 500 ao cobrar serviço duplicado | Teste de cobrança duplicada; console do Eclipse | Método `gerar()` estava sem `return` (apagado sem querer); restaurado | CT30 ✅ |
| D05 | `horasCumpridas` com 16 casas decimais | Revisão do JSON | Arredondamento para 2 casas | CT20 ✅ |
| D06 | Upload de vídeo recusado com 413 (limite padrão de 1 MB) | Upload de 21,5 MB | `UploadConfig` com limite de 50 MB | CT36 ✅ |
| D07 | Descrição da NFS-e sem datas, texto confuso ("((3h))") | Teste com o cliente Wanderley | Lista ordenada das datas e horas de cada serviço | CT29 ✅ |
| D08 | "1 serviços" (plural errado) e período "12/2026" pouco claro | Revisão da tela de Fechamentos | Plural condicional e mês por extenso | CT35 ✅ |
| D09 | F5 voltava a Agenda para o dia de hoje | Uso real da tela | Dia aberto guardado no `sessionStorage` | CT15 ✅ |
| D10 | No tema claro, textos do menu e campos ficavam ilegíveis | Revisão visual | Variáveis redefinidas no menu e regra global para formulários | CT39 ✅ |
| D11 | Backend lia o banco errado após reiniciar | Agenda vazia com dados no Compass | URI do MongoDB definida no `main` | CT14 ✅ |
| D12 | Mapa CARTO pedia chave (API KEY REQUIRED) | Teste visual do comprovante | Volta ao OpenStreetMap (sem chave) | CT25 ✅ |
| D13 | Deploy no Render falhava com `MalformedInputException` | Log do build no Render | Acentos removidos dos comentários do `application.properties` | CT49 ✅ |
| D14 | API em produção respondia 500 sem detalhe | Teste de `/api/clientes` no ar; log vazio | `printStackTrace` no tratador geral revelou `bad auth`: senha errada no `MONGODB_URI` do Render; endereço recopiado do Compass | CT49 ✅ |
| D15 | Vercel mostrava 404 ("This page doesn't exist") | Primeiro acesso ao site | Output Directory ajustado para `dist/frontend/browser` | CT49 ✅ |
| D16 | Site no ar **sem login real** (qualquer pessoa acessava a API) | Revisão de segurança após o deploy | `AuthController` + `AuthInterceptor` no backend; `auth-interceptor` e `authGuard` no Angular; senha em variável de ambiente | CT42–CT47 ✅ |
| D17 | Cliente cadastrado **duas vezes** (Oliveira dos Santos) | Uso real: servidor demorou ~50 s e houve clique duplo | Sinal `salvando` trava o botão e mostra "Salvando…" | CT50 ✅ |
| D18 | Servidor gratuito do Render dormia: 1º acesso lento e login perdido | Uso real na volta do almoço | Endpoint `/api/publico/ping` + cron-job.org a cada 10 min | CT51 ✅ |

## 6. Resumo

| Total de casos | ✅ Passou | ⏳ A executar | ❌ Falhou |
|---|---|---|---|
| 56 | 52 | 4 | 0 |

Foram encontrados e corrigidos **18 defeitos** (D01–D18). Os casos ⏳ (CT34, CT37, CT38 e CT48) cobrem regras já implementadas e ficam registrados para execução na próxima rodada de testes.
