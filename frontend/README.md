# JJ Rota · Frontend

Aplicação **Angular** do JJ Rota, pensada primeiro para o celular.

> O projeto será criado com o Angular CLI (`ng new jj-rota-front`) no início da implementação.

## Telas (ver protótipos em `docs/prototipos`)

| Tela | Rota | Acesso |
|---|---|---|
| Login | `/login` | Público |
| Agenda | `/agenda` | Admin |
| Novo pedido | `/servicos/novo` | Admin |
| Saída em andamento | `/servicos/:id` | Admin |
| Clientes | `/clientes` | Admin |
| Fechamentos | `/fechamentos` e `/fechamentos/:id` | Admin |
| Comprovantes do cliente | `/c/:tokenAcesso` | Público com token |

## Estrutura de pastas planejada

```
src/app/
├── core/          # Serviços HTTP, interceptor do token JWT, guarda de rotas
├── shared/        # Componentes reutilizáveis (cartão, status, botão)
├── models/        # Interfaces TypeScript (Cliente, Servico, Fechamento...)
└── pages/
    ├── login/
    ├── agenda/
    ├── servico-form/
    ├── servico-detalhe/
    ├── clientes/
    ├── fechamentos/
    └── cliente-publico/
```

## Recursos do navegador usados

- **Geolocalização** (`navigator.geolocation`) para registrar o local de início e fim da saída.
- **Câmera/arquivos** (`<input type="file" accept="video/*">`) para enviar o vídeo.
- **Link do WhatsApp** (`https://wa.me/55DDDNUMERO?text=...`) para compartilhar o comprovante.
