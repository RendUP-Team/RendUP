export type StatusReconciliacao = "CONSISTENTE" | "DIVERGENCIA";

export interface ReconciliacaoDivergencia {
  id: string;
  tipo: string;
  referenciaId: string | null;
  usuarioId: string | null;
  investimentoId: string | null;
  campo: string;
  valorEsperado: number | null;
  valorRegistrado: number | null;
  diferenca: number | null;
  descricao: string;
}

export interface Reconciliacao {
  id: string;
  status: StatusReconciliacao;
  executadaEm: string;
  usuarioExecutorId: string;
  usuarioExecutorNome: string;
  usuariosConferidos: number;
  investimentosConferidos: number;
  movimentacoesConferidas: number;
  saldoRegistrado: number;
  saldoDerivado: number;
  investimentosRegistrados: number;
  contratacoesDerivadas: number;
  resgatesDerivados: number;
  quantidadeDivergencias: number;
  mensagem: string;
  divergencias: ReconciliacaoDivergencia[];
}

export interface ReconciliacoesPage {
  content: Reconciliacao[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}
