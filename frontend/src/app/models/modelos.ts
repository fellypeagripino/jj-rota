// Espelho dos models do backend (Java) no frontend

export type TipoCliente = 'ORGAO_PUBLICO' | 'COMERCIO' | 'EVENTO' | 'FAMILIA' | 'FUNERARIA';
export type TipoServico = 'COMERCIAL' | 'UTILIDADE_PUBLICA' | 'EVENTO' | 'FALECIMENTO';
export type StatusServico =
  'AGUARDANDO_MATERIAL' | 'AGENDADO' | 'EM_ANDAMENTO' | 'CONCLUIDO' | 'CANCELADO';

export interface Cliente {
  id?: string;
  nome: string;
  tipo: TipoCliente;
  cpfCnpj?: string;
  telefone: string;
  cidade?: string;
  ativo?: boolean;
  tokenAcesso?: string;
}

export interface Localizacao {
  latitude: number;
  longitude: number;
}

export interface Saida {
  numero: number;
  turno: 'MANHA' | 'TARDE';
  inicio: string;
  fim?: string;
  localInicio?: Localizacao;
  localFim?: Localizacao;
  rua?: string;
  registroManual: boolean;
  justificativa?: string;
  videoArquivo?: string;
}

export interface Servico {
  id?: string;
  clienteId: string;
  solicitanteNome?: string;
  solicitanteSetor?: string;
  tipo: TipoServico;
  descricao?: string;
  cidade: string;
  dataHora: string; // vem do Java como "2026-12-15T08:00:00"
  horasContratadas: number;
  valor?: number;
  status?: StatusServico;
  saidas?: Saida[];
}

export type StatusPagamento = 'PENDENTE' | 'PAGO';
export type FormaPagamento = 'PIX' | 'TRANSFERENCIA' | 'DINHEIRO';

export interface Fechamento {
  id?: string;
  clienteId: string;
  servicoIds: string[];
  periodo: string;
  totalHoras: number;
  subtotal: number;
  desconto: number;
  total: number;
  nfseDescricao: string;
  nfseNumero?: string;
  status: StatusPagamento;
  formaPagamento?: FormaPagamento;
  dataPagamento?: string;
}
// ===== Página pública do cliente (link pelo WhatsApp) =====
// Só o que o cliente pode ver: sem valores, sem ids (LGPD)
export interface ServicoPublico {
  descricao: string;
  cidade: string;
  dataHora: string;
  horasContratadas: number;
  horasCumpridas: number;
  status: StatusServico;
  saidas: Saida[];
}

export interface Comprovante {
  cliente: string;
  servicos: ServicoPublico[];
}
