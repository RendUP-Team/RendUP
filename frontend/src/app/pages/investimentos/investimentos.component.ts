import { CommonModule } from "@angular/common";
import { Component, OnInit, inject, signal } from "@angular/core";
import { FormsModule } from "@angular/forms";
import { finalize } from "rxjs";

import type {
  InvestimentoConsulta,
  InvestimentoConsultaDetalhe,
  StatusInvestimento,
} from "../../models/investimento.models";
import type { TipoProduto } from "../../models/produto.models";
import { InvestimentoConsultaService } from "../../services/investimento-consulta.service";

@Component({
  selector: "app-investimentos",
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: "./investimentos.component.html",
  styleUrl: "./investimentos.component.scss",
})
export class InvestimentosComponent implements OnInit {
  private readonly service = inject(InvestimentoConsultaService);

  readonly investimentos = signal<InvestimentoConsulta[]>([]);
  readonly detalhe = signal<InvestimentoConsultaDetalhe | null>(null);
  readonly carregando = signal(true);
  readonly carregandoDetalhe = signal(false);
  readonly erro = signal<string | null>(null);
  readonly erroDetalhe = signal<string | null>(null);
  readonly paginaAtual = signal(0);
  readonly totalPaginas = signal(0);
  readonly totalInvestimentos = signal(0);

  nomeProduto = "";
  status: "" | StatusInvestimento = "";
  tipoProduto: "" | TipoProduto = "";

  ngOnInit(): void {
    this.carregar();
  }

  carregar(page = this.paginaAtual()): void {
    this.carregando.set(true);
    this.erro.set(null);
    this.paginaAtual.set(page);

    this.service
      .listar({
        page,
        size: 9,
        nomeProduto: this.nomeProduto,
        status: this.status || undefined,
        tipoProduto: this.tipoProduto || undefined,
      })
      .pipe(finalize(() => this.carregando.set(false)))
      .subscribe({
        next: (pagina) => {
          this.investimentos.set(pagina.content ?? []);
          this.totalPaginas.set(pagina.totalPages ?? 0);
          this.totalInvestimentos.set(pagina.totalElements ?? 0);
        },
        error: (err) => {
          this.investimentos.set([]);
          this.totalPaginas.set(0);
          this.totalInvestimentos.set(0);
          this.erro.set(String(err?.error?.erro ?? "Não foi possível consultar seus investimentos."));
        },
      });
  }

  limparFiltros(): void {
    this.nomeProduto = "";
    this.status = "";
    this.tipoProduto = "";
    this.carregar(0);
  }

  abrirDetalhe(investimento: InvestimentoConsulta): void {
    this.detalhe.set(null);
    this.erroDetalhe.set(null);
    this.carregandoDetalhe.set(true);
    this.service
      .buscarPorId(investimento.id)
      .pipe(finalize(() => this.carregandoDetalhe.set(false)))
      .subscribe({
        next: (detalhe) => this.detalhe.set(detalhe),
        error: (err) => this.erroDetalhe.set(String(err?.error?.erro ?? "Não foi possível carregar o detalhe.")),
      });
  }

  fecharDetalhe(): void {
    this.detalhe.set(null);
    this.erroDetalhe.set(null);
  }

  paginaAnterior(): void {
    if (this.paginaAtual() > 0) this.carregar(this.paginaAtual() - 1);
  }

  proximaPagina(): void {
    if (this.paginaAtual() + 1 < this.totalPaginas()) this.carregar(this.paginaAtual() + 1);
  }

  formatarMoeda(valor: number | null): string {
    return new Intl.NumberFormat("pt-BR", { style: "currency", currency: "BRL" }).format(valor ?? 0);
  }

  formatarData(data: string | null): string {
    if (!data) return "Não informado";
    const partes = data.slice(0, 10).split("-");
    return partes.length === 3 ? `${partes[2]}/${partes[1]}/${partes[0]}` : data;
  }

  formatarDataHora(data: string | null): string {
    if (!data) return "Não informado";
    const [dataParte, horaParte] = data.split("T");
    return `${this.formatarData(dataParte)}${horaParte ? ` às ${horaParte.slice(0, 5)}` : ""}`;
  }

  formatarStatus(status: string): string {
    return status === "ATIVO" ? "Ativo" : status === "RESGATADO" ? "Resgatado" : status;
  }

  formatarTipo(tipo: string): string {
    return {
      TESOURO_SELIC: "Tesouro Selic",
      POUPANCA: "Poupança",
      FUNDO: "Fundo",
      ACAO: "Ação",
    }[tipo] ?? tipo;
  }

  formatarLiquidez(liquidez: string): string {
    return { DIARIA: "Diária", D_PLUS_N: "D+N", NO_VENCIMENTO: "No vencimento" }[liquidez] ?? liquidez;
  }

  formatarMovimentacao(tipo: string): string {
    return { DEPOSITO: "Depósito", CONTRATACAO: "Contratação", RESGATE: "Resgate" }[tipo] ?? tipo;
  }
}
