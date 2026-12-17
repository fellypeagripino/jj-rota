import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

// Página "Em breve": vitrine das próximas versões do JJ Rota.
// Não tem nada funcionando aqui — é só uma prévia visual (como trailer de jogo).
// Fica fora do menu e do login: qualquer pessoa pode abrir em /novidades.
@Component({
  selector: 'app-novidades',
  imports: [RouterLink],
  templateUrl: './novidades.html',
  styleUrl: './novidades.scss',
})
export class Novidades {
  ano = new Date().getFullYear();
}
