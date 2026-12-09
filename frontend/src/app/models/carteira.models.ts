import type { TipoProduto } from "./produto.models";

export interface CarteiraResumo {
  saldoTotal: number;
  saldoDisponivel: number;
  totalAplicado: number;
  totalInvestidoAtual: number;
  totalBloqueado: number;
  rentabilidadeTotal: number;
  quantidadeInvestimentos: number;
  temInvestimentoBloqueado: boolean;
}

export interface EvolucaoMensal {
  mes: string;
  saldoTotal: number;
}

export interface CarteiraDistribuicaoTipo {
  tipoProduto: TipoProduto;
  valorTotal: number;
  percentualCarteira: number;
  quantidadeInvestimentos: number;
}

export interface CarteiraAlertas {
  investimentosBloqueados: number;
  investimentosVencendoEmBreve: number;
  possuiAlertaBloqueio: boolean;
  possuiAlertaVencimento: boolean;
}
