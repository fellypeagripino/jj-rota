import { ActivatedRoute } from '@angular/router';
import { DatePipe } from '@angular/common';
import * as L from 'leaflet';
import { Api } from '../../services/api';
import { Comprovante as ComprovanteDados } from '../../models/modelos';
import { Component, computed, inject, signal } from '@angular/core';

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

  // Todas as saídas que têm localização (início e/ou fim)
  saidasComLocal = computed(() =>
    (this.dados()?.servicos ?? [])
      .flatMap(s => s.saidas)
      .filter(sd => sd.localInicio || sd.localFim),
  );

  constructor() {
    // Pega o código do endereço: /c/CODIGO
    const token = this.route.snapshot.paramMap.get('token') ?? '';
    this.api.comprovante(token).subscribe({
      next: d => {
        this.dados.set(d);
        this.carregando.set(false);
        // Espera o Angular desenhar a <div id="mapa"> e só depois monta o mapa
        setTimeout(() => this.desenharMapa());
      },
      error: () => {
        this.erro.set('Link inválido. Peça um novo link à JJ Publicidade.');
        this.carregando.set(false);
      },
    });
  }

  // Monta o mapa com os pontos de início (verde) e fim (azul) de cada saída
  private desenharMapa() {
    const saidas = this.saidasComLocal();
    if (!saidas.length) {
      return;
    }

    const mapa = L.map('mapa');
    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
      maxZoom: 19,
      attribution: '© OpenStreetMap',
    }).addTo(mapa);

    const todos: L.LatLngExpression[] = [];

    for (const sd of saidas) {
      const ini = sd.localInicio ? L.latLng(sd.localInicio.latitude, sd.localInicio.longitude) : null;
      const fim = sd.localFim ? L.latLng(sd.localFim.latitude, sd.localFim.longitude) : null;

      if (ini) {
        L.circleMarker(ini, { radius: 8, color: '#2fd47a', fillOpacity: 0.9 })
          .addTo(mapa)
          .bindPopup(`Início · ${new Date(sd.inicio).toLocaleTimeString('pt-BR', { hour: '2-digit', minute: '2-digit' })}`);
        todos.push(ini);
      }
      if (fim) {
        L.circleMarker(fim, { radius: 8, color: '#2f6bff', fillOpacity: 0.9 })
          .addTo(mapa)
          .bindPopup(`Fim · ${sd.fim ? new Date(sd.fim).toLocaleTimeString('pt-BR', { hour: '2-digit', minute: '2-digit' }) : ''}`);
        todos.push(fim);
      }
      // Linha ligando o início ao fim (a "rota" simplificada)
      if (ini && fim) {
        L.polyline([ini, fim], { color: '#6f9bff', weight: 3, dashArray: '6 6' }).addTo(mapa);
      }
    }

    mapa.fitBounds(L.latLngBounds(todos), { padding: [30, 30], maxZoom: 16 });
  }

    // ===== Dias contratados em ordem (do primeiro ao último), sem os cancelados =====
  servicosEmOrdem = computed(() =>
    [...(this.dados()?.servicos ?? [])]
      .filter((s) => s.status !== 'CANCELADO')
      .sort((a, b) => a.dataHora.localeCompare(b.dataHora)),
  );

  // ===== Situação ao vivo mostrada no topo =====
  // rodando  → tem serviço EM_ANDAMENTO
  // proximo  → ainda tem serviço agendado
  // concluido → tudo cumprido
  situacao = computed(() => {
    const lista = this.servicosEmOrdem();
    if (!lista.length) return null;

    const rodando = lista.find((s) => s.status === 'EM_ANDAMENTO');
    if (rodando) {
      return { tipo: 'rodando', servico: rodando, saida: rodando.saidas.find((x) => !x.fim) };
    }
    const proximo = lista.find((s) => s.status === 'AGENDADO' || s.status === 'AGUARDANDO_MATERIAL');
    if (proximo) {
      return { tipo: 'proximo', servico: proximo, saida: undefined };
    }
    return { tipo: 'concluido', servico: lista[lista.length - 1], saida: undefined };
  });

  // Manhã ou tarde pela hora do serviço ("2026-12-15T08:00:00" → 08)
  turno(dataHora: string) {
    return Number(dataHora.slice(11, 13)) < 12 ? 'Manhã' : 'Tarde';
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
