import { CommonModule } from "@angular/common";
import { Component, OnInit, inject, signal } from "@angular/core";
import { finalize } from "rxjs";

import type { Reconciliacao } from "../../../models/reconciliacao.models";
import { ReconciliacaoService } from "../../../services/reconciliacao.service";

@Component({
  selector: "app-admin-reconciliacoes",
  standalone: true,
  imports: [CommonModule],
  templateUrl: "./admin-reconciliacoes.component.html",
  styleUrl: "./admin-reconciliacoes.component.scss",
})
export class AdminReconciliacoesComponent implements OnInit {
  private readonly reconciliacaoService = inject(ReconciliacaoService);

  readonly historico = signal<Reconciliacao[]>([]);
  readonly ultimaExecucao = signal<Reconciliacao | null>(null);
  readonly carregando = signal(false);
  readonly carregandoHistorico = signal(false);
  readonly erro = signal<string | null>(null);
  readonly sucesso = signal<string | null>(null);

  ngOnInit(): void {
    this.carregarHistorico();
  }

  executar(): void {
    if (this.carregando()) return;
    this.carregando.set(true);
    this.erro.set(null);
    this.sucesso.set(null);
    this.reconciliacaoService
      .executar()
      .pipe(finalize(() => this.carregando.set(false)))
      .subscribe({
        next: (resultado) => {
          this.ultimaExecucao.set(resultado);
          this.sucesso.set(resultado.mensagem);
          this.carregarHistorico();
        },
        error: (err) => this.erro.set(String(err?.error?.erro ?? "Não foi possível executar a reconciliação.")),
      });
  }

  carregarHistorico(): void {
    this.carregandoHistorico.set(true);
    this.reconciliacaoService
      .listar()
      .pipe(finalize(() => this.carregandoHistorico.set(false)))
      .subscribe({
        next: (pagina) => this.historico.set(pagina.content ?? []),
        error: (err) => this.erro.set(String(err?.error?.erro ?? "Não foi possível carregar o histórico.")),
      });
  }

  exibir(resultado: Reconciliacao): void {
    this.ultimaExecucao.set(resultado);
    this.sucesso.set(null);
  }

  formatarData(data: string): string {
    return new Date(data).toLocaleString("pt-BR");
  }

  formatarValor(valor: number): string {
    return new Intl.NumberFormat("pt-BR", { style: "currency", currency: "BRL" }).format(valor ?? 0);
  }

  statusLabel(status: Reconciliacao["status"]): string {
    return status === "CONSISTENTE" ? "Consistente" : "Divergência encontrada";
  }
}
