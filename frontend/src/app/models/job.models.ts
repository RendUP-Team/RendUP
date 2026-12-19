export type TipoJobFinanceiro = "VALORIZACAO" | "VENCIMENTO" | "SINCRONIZACAO_CATALOGO";

export type StatusJobFinanceiro = "EXECUTANDO" | "CONCLUIDO" | "FALHA";

export interface JobExecucao {
  id: string;
  tipo: TipoJobFinanceiro;
  status: StatusJobFinanceiro;
  iniciadoEm: string;
  finalizadoEm: string | null;
  duracaoMs: number | null;
  itensProcessados: number;
  itensComFalha: number;
  falhas: string | null;
  mensagem: string;
  usuarioExecutorId: string | null;
  usuarioExecutorNome: string | null;
  reprocessamentoDeId: string | null;
}

export interface JobsPage {
  content: JobExecucao[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}
