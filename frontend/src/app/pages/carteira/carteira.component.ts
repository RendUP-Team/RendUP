import { CommonModule } from "@angular/common";
import { Component, OnInit, inject, signal } from "@angular/core";
import { RouterLink } from "@angular/router";
import { catchError, finalize, of } from "rxjs";

import type {
  CarteiraAlertas,
  CarteiraDistribuicaoTipo,
  CarteiraResumo,
  EvolucaoMensal,
} from "../../models/carteira.models";
import { CarteiraService } from "../../services/carteira.service";

const TIPO_LABEL: Record<string, string> = {
  CDB: "CDB",
  LCI: "LCI",
  LCA: "LCA",
  LC: "LC",
  TESOURO_SELIC: "Tesouro Selic",
  POUPANCA: "Poupança",
  FUNDO: "Fundo",
  ACAO: "Ação",
};

@Component({
  selector: "app-carteira",
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: "./carteira.component.html",
  styleUrl: "./carteira.component.scss",
})
export class CarteiraComponent implements OnInit {
  private readonly carteiraService = inject(CarteiraService);

  readonly resumo = signal<CarteiraResumo | null>(null);
  readonly evolucao = signal<EvolucaoMensal[]>([]);
  readonly distribuicao = signal<CarteiraDistribuicaoTipo[]>([]);
  readonly alertas = signal<CarteiraAlertas | null>(null);
  readonly carregando = signal(true);
  readonly erroResumo = signal<string | null>(null);
  readonly erroEvolucao = signal<string | null>(null);
  readonly erroDistribuicao = signal<string | null>(null);
  readonly erroAlertas = signal<string | null>(null);

  ngOnInit(): void {
    this.carregar();
  }

  carregar(): void {
    this.carregando.set(true);
    this.erroResumo.set(null);
    this.erroEvolucao.set(null);
    this.erroDistribuicao.set(null);
    this.erroAlertas.set(null);

    this.carteiraService
      .obterResumo()
      .pipe(
        catchError((erro) => {
          this.erroResumo.set(this.mensagemErro(erro, "Não foi possível carregar o resumo da carteira."));
          this.resumo.set(null);
          return of(null);
        }),
        finalize(() => this.carregando.set(false)),
      )
      .subscribe((resumo) => {
        if (resumo) this.resumo.set(resumo);
      });

    this.carteiraService.obterEvolucao().subscribe({
      next: (evolucao) => this.evolucao.set(evolucao),
      error: (erro) => {
        this.evolucao.set([]);
        this.erroEvolucao.set(this.mensagemErro(erro, "Não foi possível carregar a evolução da carteira."));
      },
    });

    this.carteiraService.obterDistribuicao().subscribe({
      next: (distribuicao) => this.distribuicao.set(distribuicao),
      error: (erro) => {
        this.distribuicao.set([]);
        this.erroDistribuicao.set(this.mensagemErro(erro, "Não foi possível carregar a distribuição."));
      },
    });

    this.carteiraService.obterAlertas().subscribe({
      next: (alertas) => this.alertas.set(alertas),
      error: (erro) => this.erroAlertas.set(this.mensagemErro(erro, "Não foi possível carregar os alertas.")),
    });
  }

  tiposComValor(): CarteiraDistribuicaoTipo[] {
    return this.distribuicao().filter((item) => item.valorTotal > 0);
  }

  maiorValorDistribuicao(): number {
    return Math.max(...this.tiposComValor().map((item) => item.valorTotal), 1);
  }

  larguraDistribuicao(valor: number): string {
    return `${Math.max((valor / this.maiorValorDistribuicao()) * 100, 3)}%`;
  }

  maiorValorEvolucao(): number {
    return Math.max(...this.evolucao().map((item) => item.saldoTotal), 1);
  }

  alturaEvolucao(valor: number): string {
    return `${Math.max((valor / this.maiorValorEvolucao()) * 100, 8)}%`;
  }

  nomeTipo(tipo: string): string {
    return TIPO_LABEL[tipo] ?? tipo;
  }

  carteiraVazia(): boolean {
    return this.resumo()?.quantidadeInvestimentos === 0;
  }

  private mensagemErro(erro: unknown, fallback: string): string {
    if (typeof erro === "object" && erro !== null && "error" in erro) {
      const payload = (erro as { error?: unknown }).error;
      if (typeof payload === "string" && payload.trim()) return payload;
      if (typeof payload === "object" && payload !== null) {
        const message = (payload as { message?: unknown }).message;
        if (typeof message === "string" && message.trim()) return message;
      }
    }
    return fallback;
  }
}
