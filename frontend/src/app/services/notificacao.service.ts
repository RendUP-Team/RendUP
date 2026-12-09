import { HttpClient } from "@angular/common/http";
import { inject, Injectable } from "@angular/core";
import { Observable } from "rxjs";

import { environment } from "../../environments/environment";
import type { Notificacao, NotificacoesNaoLidas, NotificacoesPage } from "../models/notificacao.models";

@Injectable({ providedIn: "root" })
export class NotificacaoService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiUrl}/v1/notificacoes`;

  listar(page = 0, size = 20): Observable<NotificacoesPage> {
    return this.http.get<NotificacoesPage>(this.base, { params: { page, size } });
  }

  contarNaoLidas(): Observable<NotificacoesNaoLidas> {
    return this.http.get<NotificacoesNaoLidas>(`${this.base}/nao-lidas/count`);
  }

  marcarComoLida(id: string): Observable<Notificacao> {
    return this.http.patch<Notificacao>(`${this.base}/${id}/lida`, {});
  }

  marcarTodasComoLidas(): Observable<NotificacoesNaoLidas> {
    return this.http.patch<NotificacoesNaoLidas>(`${this.base}/lidas`, {});
  }

  reenviar(id: string): Observable<Notificacao> {
    return this.http.post<Notificacao>(`${this.base}/${id}/reenviar`, {});
  }
}
