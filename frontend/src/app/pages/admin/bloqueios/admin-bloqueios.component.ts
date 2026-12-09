import { CommonModule } from "@angular/common";
import { Component, OnInit, inject, signal } from "@angular/core";
import { FormsModule } from "@angular/forms";
import { finalize } from "rxjs";

import type { BloqueioJudicial, BloqueioJudicialRequest } from "../../../models/bloqueio.models";
import type { InvestimentoConsulta, StatusInvestimento } from "../../../models/investimento.models";
import { BloqueioService } from "../../../services/bloqueio.service";
import { InvestimentoConsultaService } from "../../../services/investimento-consulta.service";

@Component({
  selector: "app-admin-bloqueios",
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: "./admin-bloqueios.component.html",
  styleUrl: "./admin-bloqueios.component.scss",
})
export class AdminBloqueiosComponent implements OnInit {
  private readonly investimentosService = inject(InvestimentoConsultaService);
  private readonly bloqueioService = inject(BloqueioService);

  readonly investimentos = signal<InvestimentoConsulta[]>([]);
  readonly bloqueios = signal<BloqueioJudicial[]>([]);
  readonly historico = signal<BloqueioJudicial["historico"]>([]);
  readonly investimentoSelecionado = signal<InvestimentoConsulta | null>(null);
  readonly bloqueioEmEdicao = signal<BloqueioJudicial | null>(null);
  readonly bloqueioParaDesbloquear = signal<BloqueioJudicial | null>(null);
  readonly carregando = signal(true);
  readonly carregandoBloqueios = signal(false);
  readonly salvando = signal(false);
  readonly erro = signal<string | null>(null);
  readonly sucesso = signal<string | null>(null);

  nomeFiltro = "";
  statusFiltro: "" | StatusInvestimento = "";
  mostrarFormulario = false;
  form: BloqueioJudicialRequest = this.formularioVazio();

  ngOnInit(): void {
    this.carregarInvestimentos();
  }

  carregarInvestimentos(): void {
    this.carregando.set(true);
    this.erro.set(null);
    this.investimentosService
      .listarAdmin({
        page: 0,
        size: 50,
        nomeProduto: this.nomeFiltro,
        status: this.statusFiltro || undefined,
      })
      .pipe(finalize(() => this.carregando.set(false)))
      .subscribe({
        next: (pagina) => this.investimentos.set(pagina.content ?? []),
        error: (err) => this.erro.set(String(err?.error?.erro ?? "Não foi possível carregar os investimentos.")),
      });
  }

  selecionarInvestimento(investimento: InvestimentoConsulta): void {
    this.investimentoSelecionado.set(investimento);
    this.mostrarFormulario = false;
    this.bloqueioEmEdicao.set(null);
    this.carregarBloqueios(investimento.id);
  }

  carregarBloqueios(investimentoId = this.investimentoSelecionado()?.id): void {
    if (!investimentoId) return;
    this.carregandoBloqueios.set(true);
    this.erro.set(null);
    this.bloqueioService.listar(investimentoId).subscribe({
      next: (bloqueios) => {
        this.bloqueios.set(bloqueios ?? []);
        this.carregarHistorico(investimentoId);
      },
      error: (err) => {
        this.carregandoBloqueios.set(false);
        this.erro.set(String(err?.error?.erro ?? "Não foi possível carregar os bloqueios."));
      },
    });
  }

  private carregarHistorico(investimentoId: string): void {
    this.bloqueioService.listarHistorico(investimentoId).subscribe({
      next: (historico) => {
        this.historico.set(historico ?? []);
        this.carregandoBloqueios.set(false);
      },
      error: (err) => {
        this.carregandoBloqueios.set(false);
        this.erro.set(String(err?.error?.erro ?? "Não foi possível carregar o histórico."));
      },
    });
  }

  novoBloqueio(): void {
    const investimento = this.investimentoSelecionado();
    if (!investimento) return;
    this.bloqueioEmEdicao.set(null);
    this.form = {
      ...this.formularioVazio(),
      valorBloqueado: investimento.valorAtual,
    };
    this.erro.set(null);
    this.mostrarFormulario = true;
  }

  editarBloqueio(bloqueio: BloqueioJudicial): void {
    this.bloqueioEmEdicao.set(bloqueio);
    this.form = {
      numeroProcesso: bloqueio.numeroProcesso,
      orgaoEmissor: bloqueio.orgaoEmissor,
      motivo: bloqueio.motivo,
      valorBloqueado: bloqueio.valorBloqueado,
      observacao: bloqueio.observacao,
    };
    this.erro.set(null);
    this.mostrarFormulario = true;
  }

  cancelarFormulario(): void {
    this.mostrarFormulario = false;
    this.bloqueioEmEdicao.set(null);
  }

  salvarBloqueio(): void {
    const investimento = this.investimentoSelecionado();
    if (!investimento || !this.formularioValido()) return;

    this.salvando.set(true);
    this.erro.set(null);
    this.sucesso.set(null);
    const bloqueio = this.bloqueioEmEdicao();
    const request = {
      ...this.form,
      numeroProcesso: this.form.numeroProcesso.trim(),
      orgaoEmissor: this.form.orgaoEmissor.trim(),
      motivo: this.form.motivo.trim(),
      observacao: this.form.observacao?.trim() || null,
    };
    const chamada = bloqueio
      ? this.bloqueioService.atualizar(investimento.id, bloqueio.id, request)
      : this.bloqueioService.criar(investimento.id, request);

    chamada.pipe(finalize(() => this.salvando.set(false))).subscribe({
      next: () => {
        this.mostrarFormulario = false;
        this.bloqueioEmEdicao.set(null);
        this.sucesso.set(bloqueio ? "Bloqueio atualizado com sucesso." : "Bloqueio criado com sucesso.");
        this.carregarBloqueios(investimento.id);
        this.carregarInvestimentos();
      },
      error: (err) => this.erro.set(String(err?.error?.erro ?? "Não foi possível salvar o bloqueio.")),
    });
  }

  pedirDesbloqueio(bloqueio: BloqueioJudicial): void {
    this.bloqueioParaDesbloquear.set(bloqueio);
  }

  cancelarDesbloqueio(): void {
    this.bloqueioParaDesbloquear.set(null);
  }

  confirmarDesbloqueio(): void {
    const investimento = this.investimentoSelecionado();
    const bloqueio = this.bloqueioParaDesbloquear();
    if (!investimento || !bloqueio) return;

    this.bloqueioParaDesbloquear.set(null);
    this.salvando.set(true);
    this.erro.set(null);
    this.bloqueioService
      .desbloquear(investimento.id, bloqueio.id)
      .pipe(finalize(() => this.salvando.set(false)))
      .subscribe({
        next: () => {
          this.sucesso.set("Bloqueio desbloqueado. O histórico foi preservado.");
          this.carregarBloqueios(investimento.id);
          this.carregarInvestimentos();
        },
        error: (err) => this.erro.set(String(err?.error?.erro ?? "Não foi possível desbloquear o bloqueio.")),
      });
  }

  formularioValido(): boolean {
    return Boolean(
      this.form.numeroProcesso.trim() &&
      this.form.orgaoEmissor.trim() &&
      this.form.motivo.trim() &&
      this.form.valorBloqueado > 0,
    );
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

  textoAcao(acao: string): string {
    return { CRIADO: "Bloqueio criado", ATUALIZADO: "Bloqueio atualizado", DESBLOQUEADO: "Bloqueio desbloqueado" }[acao] ?? acao;
  }

  private formularioVazio(): BloqueioJudicialRequest {
    return { numeroProcesso: "", orgaoEmissor: "", motivo: "", valorBloqueado: 0, observacao: null };
  }
}
