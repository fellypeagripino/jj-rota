import { Component, computed, inject, signal } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { DatePipe } from '@angular/common';
import { Api } from '../../services/api';
import { Comprovante as ComprovanteDados } from '../../models/modelos';

@Component({
  selector: 'app-comprovante',
  imports: [DatePipe],
  templateUrl: './comprovante.html',
  styleUrl: './comprovante.scss',
})
export class Comprovante {
  private route = inject(ActivatedRoute);
  private api = inject(Api);

  dados = signal<ComprovanteDados | null>(null);
  carregando = signal(true);
  erro = signal('');

  // Total de horas contratadas e cumpridas (resumo do topo)
  horasContratadas = computed(() =>
    (this.dados()?.servicos ?? []).reduce((soma, s) => soma + s.horasContratadas, 0),
  );
  horasCumpridas = computed(() =>
    (this.dados()?.servicos ?? []).reduce((soma, s) => soma + s.horasCumpridas, 0),
  );

  constructor() {
    // Pega o código do endereço: /c/CODIGO
    const token = this.route.snapshot.paramMap.get('token') ?? '';
    this.api.comprovante(token).subscribe({
      next: (d) => {
        this.dados.set(d);
        this.carregando.set(false);
      },
      error: () => {
        this.erro.set('Link inválido. Peça um novo link à JJ Publicidade.');
        this.carregando.set(false);
      },
    });
  }

  // Traduz o status do backend pra uma palavra amigável
  rotuloStatus(status: string): string {
    const mapa: Record<string, string> = {
      AGENDADO: 'Agendado',
      EM_ANDAMENTO: 'No ar agora',
      CONCLUIDO: 'Concluído',
      CANCELADO: 'Cancelado',
    };
    return mapa[status] ?? status;
  }
}
