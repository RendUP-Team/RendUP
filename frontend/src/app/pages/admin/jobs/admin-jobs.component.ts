import { CommonModule } from "@angular/common";
import { Component, OnInit, inject, signal } from "@angular/core";
import { finalize } from "rxjs";

import type { JobExecucao, TipoJobFinanceiro } from "../../../models/job.models";
import { JobService } from "../../../services/job.service";

@Component({
  selector: "app-admin-jobs",
  standalone: true,
  imports: [CommonModule],
  templateUrl: "./admin-jobs.component.html",
  styleUrl: "./admin-jobs.component.scss",
})
export class AdminJobsComponent implements OnInit {
  private readonly jobService = inject(JobService);

  readonly tipos: TipoJobFinanceiro[] = ["VALORIZACAO", "VENCIMENTO", "SINCRONIZACAO_CATALOGO"];
  readonly historico = signal<JobExecucao[]>([]);
  readonly carregandoHistorico = signal(false);
  readonly executando = signal<TipoJobFinanceiro | null>(null);
  readonly reprocessando = signal<string | null>(null);
  readonly erro = signal<string | null>(null);
  readonly sucesso = signal<string | null>(null);

  ngOnInit(): void {
    this.carregarHistorico();
  }

  executar(tipo: TipoJobFinanceiro): void {
    if (this.executando()) return;
    this.executando.set(tipo);
    this.erro.set(null);
    this.sucesso.set(null);
    this.jobService
      .executar(tipo)
      .pipe(finalize(() => this.executando.set(null)))
      .subscribe({
        next: (resultado) => {
          this.sucesso.set(resultado.mensagem);
          this.carregarHistorico();
        },
        error: (err) => this.erro.set(String(err?.error?.erro ?? "Não foi possível executar o job.")),
      });
  }

  reprocessar(job: JobExecucao): void {
    if (job.status !== "FALHA" || this.reprocessando()) return;
    this.reprocessando.set(job.id);
    this.erro.set(null);
    this.sucesso.set(null);
    this.jobService
      .reprocessar(job.id)
      .pipe(finalize(() => this.reprocessando.set(null)))
      .subscribe({
        next: (resultado) => {
          this.sucesso.set(resultado.mensagem);
          this.carregarHistorico();
        },
        error: (err) => this.erro.set(String(err?.error?.erro ?? "Não foi possível reprocessar o job.")),
      });
  }

  carregarHistorico(): void {
    this.carregandoHistorico.set(true);
    this.jobService
      .listar()
      .pipe(finalize(() => this.carregandoHistorico.set(false)))
      .subscribe({
        next: (pagina) => this.historico.set(pagina.content ?? []),
        error: (err) => this.erro.set(String(err?.error?.erro ?? "Não foi possível carregar o histórico dos jobs.")),
      });
  }

  labelTipo(tipo: TipoJobFinanceiro): string {
    return {
      VALORIZACAO: "Valorizar investimentos",
      VENCIMENTO: "Processar vencimentos",
      SINCRONIZACAO_CATALOGO: "Sincronizar catálogo",
    }[tipo];
  }

  labelStatus(status: JobExecucao["status"]): string {
    return { EXECUTANDO: "Executando", CONCLUIDO: "Concluído", FALHA: "Falha" }[status];
  }

  formatarData(data: string | null): string {
    return data ? new Date(data).toLocaleString("pt-BR") : "Em andamento";
  }
}
