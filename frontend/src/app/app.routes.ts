import { Routes } from '@angular/router';
import { Login } from './pages/login/login';
import { Shell } from './layout/shell/shell';
import { Agenda } from './pages/agenda/agenda';
import { NovoPedido } from './pages/novo-pedido/novo-pedido';
import { Clientes } from './pages/clientes/clientes';
import { Fechamentos } from './pages/fechamentos/fechamentos';
import { Comprovante } from './pages/comprovante/comprovante';
import { authGuard } from './services/auth-guard';
import { Novidades } from './pages/novidades/novidades';
export const routes: Routes = [
  { path: '', redirectTo: 'login', pathMatch: 'full' },
  { path: 'login', component: Login },
  { path: 'c/:token', component: Comprovante },
  { path: 'novidades', component: Novidades },
  

  // Telas internas: ficam DENTRO do shell (com o menu)
  {
    path: '',
    component: Shell,
    canActivate: [authGuard],
    children: [
      { path: 'agenda', component: Agenda },
      { path: 'novo-pedido', component: NovoPedido },
      { path: 'clientes', component: Clientes },
      { path: 'fechamentos', component: Fechamentos },
    ],
  },

  // Página pública do cliente (link pelo WhatsApp): sem menu e sem login
  { path: 'c/:token', component: Comprovante },

  // Qualquer endereço que não existe → volta pro login
  { path: '**', redirectTo: 'login' },
];
