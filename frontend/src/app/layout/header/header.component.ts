import { CommonModule } from "@angular/common";
import { Component, OnInit, inject, signal } from "@angular/core";
import { Router, RouterLink } from "@angular/router";
import { finalize } from "rxjs";

import { AuthService } from "../../core/auth/auth.service";
import { AuthState } from "../../core/state/auth.state";
import { SaldoState } from "../../core/state/saldo.state";
import { DepositarModalComponent } from "../../shared/components/depositar-modal/depositar-modal.component";
import { SaldoService } from "../../services/saldo.service";
import { NotificacaoService } from "../../services/notificacao.service";
import type { Notificacao } from "../../models/notificacao.models";

@Component({
  selector: "app-header",
  standalone: true,
  imports: [CommonModule, RouterLink, DepositarModalComponent],
  templateUrl: "./header.component.html",
  styleUrl: "./header.component.scss",
})
export class HeaderComponent implements OnInit {
  private readonly authService = inject(AuthService);
  private readonly authState = inject(AuthState);
  private readonly saldoService = inject(SaldoService);
  private readonly saldoState = inject(SaldoState);
  private readonly router = inject(Router);
  private readonly notificacaoService = inject(NotificacaoService);

  readonly usuario = this.authState.usuario;
  readonly saldoDisponivel = this.saldoState.saldoDisponivel;
  readonly carregandoSaldo = this.saldoState.loading;
  readonly menuAberto = signal(false);
  readonly depositoAberto = signal(false);
  readonly depositando = signal(false);
  readonly erroDeposito = signal<string | null>(null);
  readonly notificacoes = signal<Notificacao[]>([]);
  readonly notificacoesNaoLidas = signal(0);
  readonly notificacoesAbertas = signal(false);
  readonly carregandoNotificacoes = signal(false);
  readonly erroNotificacoes = signal<string | null>(null);

  ngOnInit(): void {
    if (this.ehInvestidor()) this.recarregarSaldo();
    this.carregarNotificacoes();
  }

  ehInvestidor(): boolean {
    const usuario = this.usuario();
    return usuario?.perfilUsuario === "INVESTIDOR" || usuario?.permissoes?.includes("ROLE_INVESTIDOR") === true;
  }

  recarregarSaldo(): void {
    this.saldoState.setLoading(true);
    this.saldoState.setErro(null);
    this.saldoService
      .obterSaldo()
      .pipe(finalize(() => this.saldoState.setLoading(false)))
      .subscribe({
        next: (resposta) => {
          this.saldoState.setSaldoDisponivel(resposta.saldoDisponivel);
          this.saldoState.setErro(null);
        },
        error: () => {
          this.saldoState.setSaldoDisponivel(0);
          this.saldoState.setErro("Não foi possível consultar o saldo.");
        },
      });
  }

  abrirDeposito(): void {
    this.erroDeposito.set(null);
    this.depositoAberto.set(true);
  }

  fecharDeposito(): void {
    if (this.depositando()) return;
    this.depositoAberto.set(false);
    this.erroDeposito.set(null);
  }

  confirmarDeposito(valor: number): void {
    if (this.depositando()) return;

    this.depositando.set(true);
    this.erroDeposito.set(null);
    this.saldoService
      .depositar({ valor, confirmar: true })
      .pipe(finalize(() => this.depositando.set(false)))
      .subscribe({
        next: (resposta) => {
          this.saldoState.setSaldoDisponivel(resposta.saldoDisponivel);
          this.saldoState.setErro(null);
          this.depositoAberto.set(false);
        },
        error: (err) => {
          this.erroDeposito.set(
            String(err?.error?.erro ?? err?.message ?? "Não foi possível realizar o depósito."),
          );
        },
      });
  }

  toggleMenu(): void {
    this.menuAberto.update((aberto) => !aberto);
  }

  toggleNotificacoes(): void {
    this.notificacoesAbertas.update((aberto) => !aberto);
    if (this.notificacoesAbertas()) this.carregarNotificacoes();
  }

  carregarNotificacoes(): void {
    if (!this.usuario()) return;
    this.carregandoNotificacoes.set(true);
    this.erroNotificacoes.set(null);
    this.notificacaoService
      .listar(0, 5)
      .pipe(finalize(() => this.carregandoNotificacoes.set(false)))
      .subscribe({
        next: (pagina) => this.notificacoes.set(pagina.content ?? []),
        error: (err) => this.erroNotificacoes.set(String(err?.error?.erro ?? "Não foi possível carregar os avisos.")),
      });
    this.notificacaoService.contarNaoLidas().subscribe({
      next: (resposta) => this.notificacoesNaoLidas.set(resposta.quantidade),
      error: () => this.notificacoesNaoLidas.set(0),
    });
  }

  marcarNotificacaoComoLida(notificacao: Notificacao): void {
    if (notificacao.lida) return;
    this.notificacaoService.marcarComoLida(notificacao.id).subscribe({
      next: (atualizada) => {
        this.substituirNotificacao(atualizada);
        this.notificacoesNaoLidas.update((quantidade) => Math.max(0, quantidade - 1));
      },
    });
  }

  marcarTodasComoLidas(): void {
    this.notificacaoService.marcarTodasComoLidas().subscribe({
      next: () => {
        this.notificacoes.update((itens) => itens.map((item) => ({ ...item, lida: true })));
        this.notificacoesNaoLidas.set(0);
      },
    });
  }

  reenviarNotificacao(notificacao: Notificacao): void {
    this.notificacaoService.reenviar(notificacao.id).subscribe({
      next: (atualizada) => this.substituirNotificacao(atualizada),
    });
  }

  tipoNotificacaoLabel(tipo: Notificacao["tipo"]): string {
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

  formatarDataNotificacao(data: string): string {
    return new Date(data).toLocaleString("pt-BR");
  }

  fecharMenu(): void {
    this.menuAberto.set(false);
  }

  fecharNotificacoes(): void {
    this.notificacoesAbertas.set(false);
  }

  sair(): void {
    this.fecharMenu();
    this.authService.logout();
    this.router.navigateByUrl("/login");
  }

  private substituirNotificacao(atualizada: Notificacao): void {
    this.notificacoes.update((itens) => itens.map((item) => (item.id === atualizada.id ? atualizada : item)));
  }
}
