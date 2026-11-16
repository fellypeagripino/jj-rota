# JJ Rota · Backend

API REST do JJ Rota em **Java 17+ com Spring Boot 3** e **MongoDB**.

> O projeto Spring Boot será gerado no [Spring Initializr](https://start.spring.io) no início da implementação, com as configurações abaixo.

## Configuração do projeto (Spring Initializr)

| Campo | Valor |
|---|---|
| Project | Maven |
| Language | Java |
| Group | `com.jjpublicidade` |
| Artifact | `jjrota` |
| Package | `com.jjpublicidade.jjrota` |
| Java | 17 ou superior |

## Dependências

| Dependência | Para quê |
|---|---|
| Spring Web | Criar a API REST |
| Spring Data MongoDB | Acesso ao banco MongoDB |
| Spring Security | Autenticação e proteção das rotas |
| Validation | Validar dados recebidos (campos obrigatórios etc.) |
| Spring Boot DevTools | Reinício automático durante o desenvolvimento |
| Lombok | Reduzir código repetitivo (getters, setters, construtores) |
| JJWT (io.jsonwebtoken) | Gerar e validar tokens JWT |
| OpenPDF | Gerar o relatório mensal em PDF |

## Estrutura de pacotes planejada

```
src/main/java/com/jjpublicidade/jjrota/
├── config/        # Segurança (JWT), CORS, agendamento
├── controller/    # Endpoints REST
├── service/       # Regras de negócio (preço, conflito, fechamento)
├── repository/    # Interfaces Spring Data MongoDB
├── model/         # Documentos: Usuario, Cliente, Contrato, Rota, Servico, Fechamento
│   ├── embedded/  # Saida, Solicitante, Localizacao, Recorrencia
│   └── enums/     # TipoCliente, Modalidade, TipoServico, StatusServico, Turno, FormaPagamento, StatusPagamento
├── dto/           # Objetos de entrada e saída da API
├── storage/       # StorageService (vídeos)
└── exception/     # Tratamento de erros
```

## Endpoints planejados

| Método | Rota | Descrição | Acesso |
|---|---|---|---|
| POST | `/api/auth/login` | Login do administrador | Público |
| GET/POST/PUT | `/api/clientes` | Gerenciar clientes | Admin |
| GET/POST/PUT | `/api/contratos` | Gerenciar contratos | Admin |
| GET/POST/PUT | `/api/rotas` | Gerenciar rotas | Admin |
| GET | `/api/servicos?data=` | Agenda do dia/semana | Admin |
| POST | `/api/servicos` | Registrar pedido (verifica conflito e calcula valor) | Admin |
| PATCH | `/api/servicos/{id}/remarcar` | Remarcar serviço | Admin |
| PATCH | `/api/servicos/{id}/cancelar` | Cancelar serviço | Admin |
| POST | `/api/servicos/{id}/saidas` | Iniciar saída (hora + localização) | Admin |
| PATCH | `/api/servicos/{id}/saidas/{n}/finalizar` | Finalizar saída | Admin |
| POST | `/api/servicos/{id}/saidas/{n}/video` | Enviar vídeo de comprovação | Admin |
| GET/POST | `/api/fechamentos` | Gerar e listar fechamentos | Admin |
| PATCH | `/api/fechamentos/{id}/pagamento` | Registrar pagamento | Admin |
| GET | `/api/publico/{tokenAcesso}` | Comprovantes do cliente (link) | Público com token |
| GET | `/api/publico/{tokenAcesso}/relatorio?mes=` | Relatório mensal em PDF | Público com token |

## Variáveis de ambiente

| Variável | Descrição |
|---|---|
| `MONGODB_URI` | String de conexão do MongoDB |
| `JWT_SECRET` | Chave secreta para assinar os tokens |
| `VIDEOS_DIR` | Pasta onde os vídeos são salvos |
