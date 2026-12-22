import type { TipoLiquidez, TipoProduto } from "./produto.models";

export type StatusInvestimento = "ATIVO" | "RESGATADO";
export type TipoMovimentacaoSaldo = "DEPOSITO" | "CONTRATACAO" | "RESGATE";

export interface InvestimentoConsulta {
  id: string;
  usuarioId: string;
  usuarioNome: string;
  usuarioEmail: string;
  produtoId: string;
  nomeProduto: string;
  tipoProduto: TipoProduto;
  status: StatusInvestimento;
  valorAplicado: number;
  valorAtual: number;
  dataAplicacao: string;
  dataVencimento: string | null;
  rentabilidadePercentual: number | null;
  taxaContratada: number | null;
  indexador: string | null;
  carenciaDias: number | null;
  liquidez: TipoLiquidez;
  nivelRisco: string;
  bloqueado: boolean;
  falha: boolean;
  atualizadoEm: string | null;
}

export interface MovimentacaoSaldo {
  id: string;
  investimentoId: string | null;
  tipo: TipoMovimentacaoSaldo;
  valor: number;
  saldoAntes: number;
  saldoApos: number;
  dataMovimentacao: string;
}

export interface InvestimentoConsultaDetalhe extends InvestimentoConsulta {
  movimentacoes: MovimentacaoSaldo[];
}

export interface PaginaInvestimentos {
  content: InvestimentoConsulta[];
  number: number;
  size: number;
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
}

export interface InvestimentoFiltros {
  status?: StatusInvestimento;
  tipoProduto?: TipoProduto;
  nomeProduto?: string;
  usuario?: string;
  vencimentoAte?: string;
  bloqueado?: boolean;
  falha?: boolean;
  page?: number;
  size?: number;
}
