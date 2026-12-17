import { Component, inject } from '@angular/core';
import { Tema } from '../../services/tema';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
@Component({
  selector: 'app-shell',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './shell.html',
  styleUrl: './shell.scss',
})
export class Shell {
  tema = inject(Tema);
  private router = inject(Router);

  // Sair: apaga a chave do login e volta pra tela de entrada
  sair() {
    localStorage.removeItem('jjrota-token');
    this.router.navigate(['/login']);
  }
}
