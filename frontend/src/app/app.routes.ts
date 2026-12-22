import { Routes } from "@angular/router";

import { authGuard } from "./core/auth/auth.guard";
import { adminGuard } from "./core/auth/admin.guard";
import { produtoAdminGuard } from "./core/auth/produto-admin.guard";
import { LoginComponent } from "./pages/auth/login/login.component";
import { RegistroComponent } from "./pages/auth/registro/registro.component";
import { MainLayoutComponent } from "./layout/main-layout/main-layout.component";

export const routes: Routes = [
  { path: "", pathMatch: "full", redirectTo: "login" },
  { path: "login", component: LoginComponent },
  { path: "registro", component: RegistroComponent },
  {
    path: "",
    component: MainLayoutComponent,
    canActivate: [authGuard],
    children: [
      {
        path: "dashboard",
        loadComponent: () => import("./pages/dashboard/dashboard.component").then((m) => m.DashboardComponent),
      },
      {
        path: "produtos",
        loadComponent: () => import("./pages/produtos/produtos.component").then((m) => m.ProdutosComponent),
      },
      {
        path: "produtos/:id",
        loadComponent: () =>
          import("./pages/produtos/detalhe/produto-detalhe.component").then((m) => m.ProdutoDetalheComponent),
      },
      {
        path: "contratacao/:produtoId",
        loadComponent: () =>
          import("./pages/contratacao/contratacao.component").then((m) => m.ContratacaoComponent),
      },
      {
        path: "resgate/:investimentoId",
        loadComponent: () => import("./pages/resgate/resgate.component").then((m) => m.ResgateComponent),
      },
      {
        path: "resgates",
        loadComponent: () =>
          import("./pages/resgates-disponiveis/resgates-disponiveis.component").then(
            (m) => m.ResgatesDisponiveisComponent,
          ),
      },
      {
        path: "simulador",
        loadComponent: () => import("./pages/simulador/simulador.component").then((m) => m.SimuladorComponent),
      },
      {
        path: "simulacoes",
        loadComponent: () => import("./pages/simulacoes/simulacoes.component").then((m) => m.SimulacoesComponent),
      },
      {
        path: "investimentos",
        loadComponent: () => import("./pages/investimentos/investimentos.component").then((m) => m.InvestimentosComponent),
      },
      {
        path: "carteira",
        loadComponent: () => import("./pages/carteira/carteira.component").then((m) => m.CarteiraComponent),
      },
      {
        path: "notificacoes",
        loadComponent: () =>
          import("./pages/notificacoes/notificacoes.component").then((m) => m.NotificacoesComponent),
      },
      {
        path: "perfil",
        loadComponent: () => import("./pages/perfil/perfil.component").then((m) => m.PerfilComponent),
      },
      {
        path: "admin/usuarios",
        canActivate: [adminGuard],
        loadComponent: () =>
          import("./pages/admin/usuarios/admin-usuarios.component").then((m) => m.AdminUsuariosComponent),
      },
      {
        path: "admin/investimentos",
        canActivate: [adminGuard],
        loadComponent: () =>
          import("./pages/admin/investimentos/admin-investimentos.component").then(
            (m) => m.AdminInvestimentosComponent,
          ),
      },
      {
        path: "admin/produtos",
        canActivate: [produtoAdminGuard],
        loadComponent: () =>
          import("./pages/admin/produtos/admin-produtos.component").then((m) => m.AdminProdutosComponent),
      },
      {
        path: "admin/regras-financeiras",
        canActivate: [adminGuard],
        loadComponent: () =>
          import("./pages/admin/regras-financeiras/admin-regras-financeiras.component").then(
            (m) => m.AdminRegrasFinanceirasComponent,
          ),
      },
      {
        path: "admin/bloqueios",
        canActivate: [adminGuard],
        loadComponent: () =>
          import("./pages/admin/bloqueios/admin-bloqueios.component").then((m) => m.AdminBloqueiosComponent),
      },
      {
        path: "admin/reconciliacoes",
        canActivate: [adminGuard],
        loadComponent: () =>
          import("./pages/admin/reconciliacoes/admin-reconciliacoes.component").then(
            (m) => m.AdminReconciliacoesComponent,
          ),
      },
      {
        path: "admin/jobs",
        canActivate: [adminGuard],
        loadComponent: () => import("./pages/admin/jobs/admin-jobs.component").then((m) => m.AdminJobsComponent),
      },
    ],
  },
  { path: "**", redirectTo: "login" },
];
