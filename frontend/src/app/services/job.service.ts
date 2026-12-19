import { HttpClient } from "@angular/common/http";
import { inject, Injectable } from "@angular/core";
import { Observable } from "rxjs";

import { environment } from "../../environments/environment";
import type { JobExecucao, JobsPage, TipoJobFinanceiro } from "../models/job.models";

@Injectable({ providedIn: "root" })
export class JobService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiUrl}/v1/jobs`;

  executar(tipo: TipoJobFinanceiro): Observable<JobExecucao> {
    return this.http.post<JobExecucao>(`${this.base}/${tipo}`, {});
  }

  listar(page = 0, size = 20): Observable<JobsPage> {
    return this.http.get<JobsPage>(this.base, { params: { page, size } });
  }

  reprocessar(id: string): Observable<JobExecucao> {
    return this.http.post<JobExecucao>(`${this.base}/${id}/reprocessar`, {});
  }
}
