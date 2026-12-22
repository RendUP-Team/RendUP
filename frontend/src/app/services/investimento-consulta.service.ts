import { HttpClient, HttpParams } from "@angular/common/http";
import { inject, Injectable } from "@angular/core";

import { environment } from "../../environments/environment";
import type {
  InvestimentoConsultaDetalhe,
  InvestimentoFiltros,
  MovimentacaoSaldo,
  PaginaInvestimentos,
} from "../models/investimento.models";

@Injectable({ providedIn: "root" })
export class InvestimentoConsultaService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiUrl}/v1/investimentos`;

  listar(filtros: InvestimentoFiltros = {}) {
    let params = new HttpParams()
      .set("page", String(filtros.page ?? 0))
      .set("size", String(filtros.size ?? 9));

    if (filtros.status) params = params.set("status", filtros.status);
    if (filtros.tipoProduto) params = params.set("tipoProduto", filtros.tipoProduto);
    if (filtros.nomeProduto?.trim()) params = params.set("nomeProduto", filtros.nomeProduto.trim());

    return this.http.get<PaginaInvestimentos>(this.base, { params });
  }

  buscarPorId(id: string) {
    return this.http.get<InvestimentoConsultaDetalhe>(`${this.base}/${id}`);
  }

  listarAdmin(filtros: InvestimentoFiltros = {}) {
    let params = new HttpParams()
      .set("page", String(filtros.page ?? 0))
      .set("size", String(filtros.size ?? 20));

    if (filtros.status) params = params.set("status", filtros.status);
    if (filtros.tipoProduto) params = params.set("tipoProduto", filtros.tipoProduto);
    if (filtros.nomeProduto?.trim()) params = params.set("nomeProduto", filtros.nomeProduto.trim());
    if (filtros.usuario?.trim()) params = params.set("usuario", filtros.usuario.trim());
    if (filtros.vencimentoAte) params = params.set("vencimentoAte", filtros.vencimentoAte);
    if (filtros.bloqueado !== undefined) params = params.set("bloqueado", String(filtros.bloqueado));
    if (filtros.falha !== undefined) params = params.set("falha", String(filtros.falha));

    return this.http.get<PaginaInvestimentos>(`${this.base}/admin`, { params });
  }

  listarMovimentacoes(id: string, page = 0, size = 20) {
    const params = new HttpParams().set("page", String(page)).set("size", String(size));
    return this.http.get<{ content: MovimentacaoSaldo[]; totalPages: number; totalElements: number }>(
      `${this.base}/${id}/movimentacoes`,
      { params },
    );
  }
}
