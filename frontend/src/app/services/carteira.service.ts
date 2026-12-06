import { HttpClient, HttpErrorResponse } from "@angular/common/http";
import { inject, Injectable } from "@angular/core";
import { Observable, TimeoutError, catchError, throwError, timeout } from "rxjs";

import { environment } from "../../environments/environment";
import type {
  CarteiraAlertas,
  CarteiraDistribuicaoTipo,
  CarteiraResumo,
  EvolucaoMensal,
} from "../models/carteira.models";

@Injectable({ providedIn: "root" })
export class CarteiraService {
  private static readonly TIMEOUT_MS = 10000;
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiUrl}/v1/carteira`;

  obterResumo(): Observable<CarteiraResumo> {
    return this.comTimeout(this.http.get<CarteiraResumo>(this.base));
  }

  obterEvolucao(): Observable<EvolucaoMensal[]> {
    return this.comTimeout(this.http.get<EvolucaoMensal[]>(`${this.base}/evolucao`));
  }

  obterDistribuicao(): Observable<CarteiraDistribuicaoTipo[]> {
    return this.comTimeout(this.http.get<CarteiraDistribuicaoTipo[]>(`${this.base}/distribuicao`));
  }

  obterAlertas(): Observable<CarteiraAlertas> {
    return this.comTimeout(this.http.get<CarteiraAlertas>(`${this.base}/alertas`));
  }

  private comTimeout<T>(request: Observable<T>): Observable<T> {
    return request.pipe(
      timeout(CarteiraService.TIMEOUT_MS),
      catchError((erro: unknown) => {
        if (!(erro instanceof TimeoutError)) {
          return throwError(() => erro);
        }
        return throwError(
          () =>
            new HttpErrorResponse({
              status: 408,
              statusText: "Request Timeout",
              error: { message: "A consulta da carteira demorou mais do que o esperado." },
            }),
        );
      }),
    );
  }
}
