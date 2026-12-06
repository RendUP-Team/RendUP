import type { StatusInvestimento, InvestimentoConsulta } from "./investimento.models";

export type StatusBloqueio = "ATIVO" | "DESBLOQUEADO";
export type AcaoBloqueioJudicial = "CRIADO" | "ATUALIZADO" | "DESBLOQUEADO";

export interface BloqueioJudicialRequest {
  numeroProcesso: string;
  orgaoEmissor: string;
  motivo: string;
  valorBloqueado: number;
  observacao?: string | null;
}

export interface BloqueioHistorico {
  id: string;
  bloqueioId: string;
  acao: AcaoBloqueioJudicial;
  usuarioExecutorId: string;
  usuarioExecutorNome: string;
  numeroProcesso: string;
  orgaoEmissor: string;
  motivo: string;
  valorBloqueado: number;
  status: StatusBloqueio;
  observacao: string | null;
  dataEvento: string;
}

export interface BloqueioJudicial {
  id: string;
  investimentoId: string;
  numeroProcesso: string;
  orgaoEmissor: string;
  motivo: string;
  usuarioResponsavelId: string;
  usuarioResponsavelNome: string;
  valorBloqueado: number;
  dataBloqueio: string;
  dataDesbloqueio: string | null;
  status: StatusBloqueio;
  observacao: string | null;
  createdAt: string;
  updatedAt: string;
  historico: BloqueioHistorico[];
}

export type InvestimentoAdministrativo = InvestimentoConsulta & {
  status: StatusInvestimento;
};
