import { Routes } from '@angular/router';
import { Login } from './pages/login/login';
import { Shell } from './layout/shell/shell';
import { Agenda } from './pages/agenda/agenda';

export const routes: Routes = [
  { path: '', redirectTo: 'login', pathMatch: 'full' },
  { path: 'login', component: Login },

  // Telas internas: ficam DENTRO do shell (com o menu)
  {
    path: '',
    component: Shell,
    children: [
      { path: 'agenda', component: Agenda },
    ],
  },

  // Qualquer endereço que não existe → volta pro login
  { path: '**', redirectTo: 'login' },
];
