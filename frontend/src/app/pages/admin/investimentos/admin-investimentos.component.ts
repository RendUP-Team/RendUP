import { CommonModule } from "@angular/common";
import { Component, OnInit, inject, signal } from "@angular/core";
import { FormsModule } from "@angular/forms";
import { finalize } from "rxjs";

import type {
  InvestimentoConsulta,
  InvestimentoFiltros,
  StatusInvestimento,
} from "../../../models/investimento.models";
import type { TipoProduto } from "../../../models/produto.models";
import { InvestimentoConsultaService } from "../../../services/investimento-consulta.service";

@Component({
  selector: "app-admin-investimentos",
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: "./admin-investimentos.component.html",
  styleUrl: "./admin-investimentos.component.scss",
})
export class AdminInvestimentosComponent implements OnInit {
  private readonly investimentoService = inject(InvestimentoConsultaService);

  readonly investimentos = signal<InvestimentoConsulta[]>([]);
  readonly carregando = signal(false);
  readonly erro = signal<string | null>(null);
  readonly paginaAtual = signal(0);
  readonly totalPaginas = signal(0);
  readonly totalRegistros = signal(0);

  usuarioFiltro = "";
  produtoFiltro = "";
  tipoProdutoFiltro: "" | TipoProduto = "";
  statusFiltro: "" | StatusInvestimento = "";
  vencimentoAteFiltro = "";
  bloqueadoFiltro: "" | "true" | "false" = "";
  falhaFiltro: "" | "true" | "false" = "";

  ngOnInit(): void {
    this.carregar();
  }

  carregar(page = 0): void {
    if (this.carregando()) return;
    this.carregando.set(true);
    this.erro.set(null);
    this.investimentoService
      .listarAdmin(this.montarFiltros(page))
      .pipe(finalize(() => this.carregando.set(false)))
      .subscribe({
        next: (resultado) => {
          this.investimentos.set(resultado.content ?? []);
          this.paginaAtual.set(resultado.number ?? page);
          this.totalPaginas.set(resultado.totalPages ?? 0);
          this.totalRegistros.set(resultado.totalElements ?? 0);
        },
        error: (err) => {
          this.erro.set(String(err?.error?.erro ?? "Não foi possível consultar os investimentos."));
          this.investimentos.set([]);
        },
      });
  }

  limparFiltros(): void {
    this.usuarioFiltro = "";
    this.produtoFiltro = "";
    this.tipoProdutoFiltro = "";
    this.statusFiltro = "";
    this.vencimentoAteFiltro = "";
    this.bloqueadoFiltro = "";
    this.falhaFiltro = "";
    this.carregar();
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

  statusLabel(status: StatusInvestimento): string {
    return status === "ATIVO" ? "Ativo" : "Resgatado";
  }

  tipoProdutoLabel(tipo: TipoProduto): string {
    return tipo === "ACAO" ? "Ação" : tipo;
  }

  private montarFiltros(page: number): InvestimentoFiltros {
    return {
      page,
      size: 20,
      usuario: this.usuarioFiltro,
      nomeProduto: this.produtoFiltro,
      tipoProduto: this.tipoProdutoFiltro || undefined,
      status: this.statusFiltro || undefined,
      vencimentoAte: this.vencimentoAteFiltro || undefined,
      bloqueado: this.bloqueadoFiltro === "" ? undefined : this.bloqueadoFiltro === "true",
      falha: this.falhaFiltro === "" ? undefined : this.falhaFiltro === "true",
    };
  }
}
