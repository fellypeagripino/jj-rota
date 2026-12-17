import { Component, computed, inject, signal } from '@angular/core';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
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
  dia = signal(this.diaSalvo()); // abre no último dia visto (ou hoje)
  servicos = signal<Servico[]>([]);
  clientes = signal<Cliente[]>([]);
  carregando = signal(true);
  erro = signal('');

  // ===== Saídas do carro (modo motorista) =====
  processando = signal<string | null>(null); // serviço esperando GPS/servidor
  mensagemSaida = signal('');

  // ===== Resumo do dia (recalcula sozinho) =====
  totalHoras = computed(() => this.servicos().reduce((soma, s) => soma + s.horasContratadas, 0));
  totalValor = computed(() => this.servicos().reduce((soma, s) => soma + (s.valor ?? 0), 0));

  constructor() {
    this.api.listarClientes().subscribe((lista) => this.clientes.set(lista));
    this.carregar();
  }

  carregar() {
    // Lembra o dia aberto, pra o F5 não voltar pra hoje
    sessionStorage.setItem('jjrota-dia', this.formatar(this.dia()));
    this.carregando.set(true);
    this.erro.set('');
    this.api.agenda(this.formatar(this.dia())).subscribe({
      next: (lista) => {
        this.servicos.set(lista.filter((s) => s.status !== 'CANCELADO'));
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
    const diaSemana = (base.getDay() + 6) % 7; // segunda = 0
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
    return this.clientes().find((c) => c.id === id)?.nome ?? 'Cliente';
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

  // ===== Saídas: iniciar e finalizar com localização =====

  // Pede a localização ao navegador (GPS do celular ou do notebook)
  private pegarLocalizacao(): Promise<{ latitude?: number; longitude?: number }> {
    return new Promise((resolve) => {
      if (!navigator.geolocation) {
        resolve({});
        return;
      }
      navigator.geolocation.getCurrentPosition(
        (pos) => resolve({ latitude: pos.coords.latitude, longitude: pos.coords.longitude }),
        () => resolve({}), // negou ou falhou: segue sem localização
        { enableHighAccuracy: true, timeout: 10000 },
      );
    });
  }

  async iniciarSaida(s: Servico) {
    this.processando.set(s.id!);
    const local = await this.pegarLocalizacao();
    const turno: 'MANHA' | 'TARDE' = new Date().getHours() < 12 ? 'MANHA' : 'TARDE';

    this.api.iniciarSaida(s.id!, { turno, ...local }).subscribe({
      next: () => {
        this.processando.set(null);
        this.mensagemSaida.set(
          local.latitude ? 'Saída iniciada com localização.' : 'Saída iniciada (sem localização).',
        );
        this.carregar();
      },
      error: (e: HttpErrorResponse) => {
        this.processando.set(null);
        this.mensagemSaida.set(e.error?.erro ?? 'Não foi possível iniciar a saída.');
      },
    });
  }

  async finalizarSaida(s: Servico) {
    this.processando.set(s.id!);
    const local = await this.pegarLocalizacao();

    this.api.finalizarSaida(s.id!, local).subscribe({
      next: () => {
        this.processando.set(null);
        this.mensagemSaida.set('Saída finalizada.');
        this.carregar();
      },
      error: (e: HttpErrorResponse) => {
        this.processando.set(null);
        this.mensagemSaida.set(e.error?.erro ?? 'Não foi possível finalizar a saída.');
      },
    });
  }

  // Lê o último dia visto nesta aba (se não tiver, usa hoje)
  private diaSalvo(): Date {
    const salvo = sessionStorage.getItem('jjrota-dia'); // ex.: "2026-12-23"
    if (!salvo) {
      return new Date();
    }
    const [ano, mes, dia] = salvo.split('-').map(Number);
    return new Date(ano, mes - 1, dia);
  }

  // Date → "2026-12-16" (formato que o Java espera)
  private formatar(d: Date): string {
    const mes = String(d.getMonth() + 1).padStart(2, '0');
    const dia = String(d.getDate()).padStart(2, '0');
    return `${d.getFullYear()}-${mes}-${dia}`;
  }
}
