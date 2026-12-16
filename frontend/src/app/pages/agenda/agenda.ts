import { Component, computed, inject, signal } from '@angular/core';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { Api } from '../../services/api';
import { Cliente, Servico, StatusServico } from '../../models/modelos';

@Component({
  selector: 'app-agenda',
  imports: [CurrencyPipe, DatePipe],
  templateUrl: './agenda.html',
  styleUrl: './agenda.scss',
})
export class Agenda {
  private api = inject(Api);

  // ===== Estado da tela =====
  dia = signal(new Date());
  servicos = signal<Servico[]>([]);
  clientes = signal<Cliente[]>([]);
  carregando = signal(true);
  erro = signal('');

  // ===== Resumo do dia (recalcula sozinho) =====
  totalHoras = computed(() => this.servicos().reduce((soma, s) => soma + s.horasContratadas, 0));
  totalValor = computed(() => this.servicos().reduce((soma, s) => soma + (s.valor ?? 0), 0));

  constructor() {
    this.api.listarClientes().subscribe(lista => this.clientes.set(lista));
    this.carregar();
  }

  carregar() {
    this.carregando.set(true);
    this.erro.set('');
    this.api.agenda(this.formatar(this.dia())).subscribe({
      next: lista => {
        this.servicos.set(lista.filter(s => s.status !== 'CANCELADO'));
        this.carregando.set(false);
      },
      error: () => {
        this.erro.set('Não foi possível carregar a agenda. O backend está rodando?');
        this.carregando.set(false);
      },
    });
  }

  mudarDia(dias: number) {
    const d = new Date(this.dia());
    d.setDate(d.getDate() + dias);
    this.dia.set(d);
    this.carregar();
  }

  hoje() {
    this.dia.set(new Date());
    this.carregar();
  }
    // Os 7 dias da semana do dia selecionado (segunda a domingo)
  semana = computed(() => {
    const base = new Date(this.dia());
    const diaSemana = (base.getDay() + 6) % 7;   // segunda = 0
    base.setDate(base.getDate() - diaSemana);
    return Array.from({ length: 7 }, (_, i) => {
      const d = new Date(base);
      d.setDate(base.getDate() + i);
      return d;
    });
  });

  selecionar(d: Date) {
    this.dia.set(d);
    this.carregar();
  }

  mudarSemana(semanas: number) {
    this.mudarDia(semanas * 7);
  }

  mesmoDia(a: Date, b: Date): boolean {
    return a.toDateString() === b.toDateString();
  }

  ehHoje(d: Date): boolean {
    return this.mesmoDia(d, new Date());
  }

  nomeCliente(id: string): string {
    return this.clientes().find(c => c.id === id)?.nome ?? 'Cliente';
  }

  fim(s: Servico): Date {
    const d = new Date(s.dataHora);
    d.setHours(d.getHours() + s.horasContratadas);
    return d;
  }

  rotulo(status?: StatusServico): string {
    const nomes: Record<StatusServico, string> = {
      AGUARDANDO_MATERIAL: 'Aguardando material',
      AGENDADO: 'Agendado',
      EM_ANDAMENTO: 'Na rua agora',
      CONCLUIDO: 'Concluído',
      CANCELADO: 'Cancelado',
    };
    return status ? nomes[status] : '';
  }

  // Date → "2026-12-16" (formato que o Java espera)
  private formatar(d: Date): string {
    const mes = String(d.getMonth() + 1).padStart(2, '0');
    const dia = String(d.getDate()).padStart(2, '0');
    return `${d.getFullYear()}-${mes}-${dia}`;
  }
}
