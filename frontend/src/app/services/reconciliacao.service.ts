import { HttpClient } from "@angular/common/http";
import { inject, Injectable } from "@angular/core";
import { Observable } from "rxjs";

import { environment } from "../../environments/environment";
import type { Reconciliacao, ReconciliacoesPage } from "../models/reconciliacao.models";

@Injectable({ providedIn: "root" })
export class ReconciliacaoService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiUrl}/v1/reconciliacoes`;

  executar(): Observable<Reconciliacao> {
    return this.http.post<Reconciliacao>(this.base, {});
  }

  listar(page = 0, size = 10): Observable<ReconciliacoesPage> {
    return this.http.get<ReconciliacoesPage>(this.base, { params: { page, size } });
  }

  buscar(id: string): Observable<Reconciliacao> {
    return this.http.get<Reconciliacao>(`${this.base}/${id}`);
  }
}
