import { HttpClient } from "@angular/common/http";
import { inject, Injectable } from "@angular/core";

import { environment } from "../../environments/environment";
import type {
  BloqueioHistorico,
  BloqueioJudicial,
  BloqueioJudicialRequest,
} from "../models/bloqueio.models";

@Injectable({ providedIn: "root" })
export class BloqueioService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiUrl}/v1/investimentos`;

  listar(investimentoId: string) {
    return this.http.get<BloqueioJudicial[]>(`${this.base}/${investimentoId}/bloqueios`);
  }

  listarHistorico(investimentoId: string) {
    return this.http.get<BloqueioHistorico[]>(`${this.base}/${investimentoId}/bloqueios/historico`);
  }

  criar(investimentoId: string, request: BloqueioJudicialRequest) {
    return this.http.post<BloqueioJudicial>(`${this.base}/${investimentoId}/bloqueios`, request);
  }

  atualizar(investimentoId: string, bloqueioId: string, request: BloqueioJudicialRequest) {
    return this.http.put<BloqueioJudicial>(
      `${this.base}/${investimentoId}/bloqueios/${bloqueioId}`,
      request,
    );
  }

  desbloquear(investimentoId: string, bloqueioId: string) {
    return this.http.patch<BloqueioJudicial>(
      `${this.base}/${investimentoId}/bloqueios/${bloqueioId}`,
      {},
    );
  }
}
