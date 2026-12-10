import { CommonModule } from "@angular/common";
import { Component, OnInit, inject, signal } from "@angular/core";
import { RouterLink } from "@angular/router";
import { finalize } from "rxjs";

import type { Notificacao } from "../../models/notificacao.models";
import { NotificacaoService } from "../../services/notificacao.service";

@Component({
  selector: "app-notificacoes",
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: "./notificacoes.component.html",
  styleUrl: "./notificacoes.component.scss",
})
export class NotificacoesComponent implements OnInit {
  private readonly notificacaoService = inject(NotificacaoService);

  readonly notificacoes = signal<Notificacao[]>([]);
  readonly carregando = signal(false);
  readonly processando = signal<string | null>(null);
  readonly erro = signal<string | null>(null);

  ngOnInit(): void {
    this.carregar();
  }

  carregar(): void {
    this.carregando.set(true);
    this.erro.set(null);
    this.notificacaoService
      .listar(0, 50)
      .pipe(finalize(() => this.carregando.set(false)))
      .subscribe({
        next: (pagina) => this.notificacoes.set(pagina.content ?? []),
        error: (err) => this.erro.set(String(err?.error?.erro ?? "Não foi possível carregar as notificações.")),
      });
  }

  marcarComoLida(notificacao: Notificacao): void {
    if (notificacao.lida || this.processando()) return;
    this.processando.set(notificacao.id);
    this.notificacaoService
      .marcarComoLida(notificacao.id)
      .pipe(finalize(() => this.processando.set(null)))
      .subscribe({
        next: (atualizada) => this.substituir(atualizada),
        error: (err) => this.erro.set(String(err?.error?.erro ?? "Não foi possível atualizar a notificação.")),
      });
  }

  marcarTodasComoLidas(): void {
    if (this.processando()) return;
    this.processando.set("todas");
    this.notificacaoService
      .marcarTodasComoLidas()
      .pipe(finalize(() => this.processando.set(null)))
      .subscribe({
        next: () => this.notificacoes.update((itens) => itens.map((item) => ({ ...item, lida: true }))),
        error: (err) => this.erro.set(String(err?.error?.erro ?? "Não foi possível marcar as notificações.")),
      });
  }

  reenviar(notificacao: Notificacao): void {
    if (this.processando()) return;
    this.processando.set(notificacao.id);
    this.notificacaoService
      .reenviar(notificacao.id)
      .pipe(finalize(() => this.processando.set(null)))
      .subscribe({
        next: (atualizada) => this.substituir(atualizada),
        error: (err) => this.erro.set(String(err?.error?.erro ?? "Não foi possível tentar novamente.")),
      });
  }

  tipoLabel(tipo: Notificacao["tipo"]): string {
    return {
      CONTRATACAO: "Contratação",
      VALORIZACAO: "Valorização",
      VENCIMENTO: "Vencimento",
      RESGATE: "Resgate",
      FALHA: "Falha",
      BLOQUEIO: "Bloqueio",
      DESBLOQUEIO: "Desbloqueio",
    }[tipo];
  }

  statusLabel(notificacao: Notificacao): string {
    return notificacao.statusEntrega === "ENTREGUE"
      ? "Entregue"
      : notificacao.statusEntrega === "FALHA"
        ? "Falha na entrega"
        : "Pendente";
  }

  formatarData(data: string | null): string {
    return data ? new Date(data).toLocaleString("pt-BR") : "—";
  }

  private substituir(atualizada: Notificacao): void {
    this.notificacoes.update((itens) => itens.map((item) => (item.id === atualizada.id ? atualizada : item)));
  }
}
