export type TipoNotificacao =
  | "CONTRATACAO"
  | "VALORIZACAO"
  | "VENCIMENTO"
  | "RESGATE"
  | "FALHA"
  | "BLOQUEIO"
  | "DESBLOQUEIO";

export type StatusEntregaNotificacao = "PENDENTE" | "ENTREGUE" | "FALHA";

export interface Notificacao {
  id: string;
  tipo: TipoNotificacao;
  chaveEvento: string;
  titulo: string;
  mensagem: string;
  contexto: string | null;
  statusEntrega: StatusEntregaNotificacao;
  lida: boolean;
  tentativas: number;
  erroEntrega: string | null;
  criadaEm: string;
  entregueEm: string | null;
  ultimaTentativaEm: string | null;
}

export interface NotificacoesPage {
  content: Notificacao[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

export interface NotificacoesNaoLidas {
  quantidade: number;
}
