import { Component, computed, inject, signal } from '@angular/core';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { Api } from '../../services/api';
import { Cliente, Fechamento, FormaPagamento, Servico } from '../../models/modelos';

@Component({
  selector: 'app-fechamentos',
  imports: [FormsModule, CurrencyPipe, DatePipe],
  templateUrl: './fechamentos.html',
  styleUrl: './fechamentos.scss',
})
export class Fechamentos {
  private api = inject(Api);

  fechamentos = signal<Fechamento[]>([]);
  clientes = signal<Cliente[]>([]);
  aviso = signal('');
  erro = signal('');

  // ===== Gerar fechamento =====
  mostrarForm = signal(false);
  clienteId = '';
  servicosCliente = signal<Servico[]>([]);
  selecionados = signal<string[]>([]);
  periodo = this.mesAtual();
  desconto = 0;

  // ===== Pagamento =====
  pagandoId = signal<string | null>(null);
  formaPagamento: FormaPagamento = 'PIX';

  // Guarda qual fechamento está com a nota aberta (só um por vez)
  notaAberta = signal<string | null>(null);

  // Resumo do topo
  aReceber = computed(() =>
    this.fechamentos()
      .filter((f) => f.status === 'PENDENTE')
      .reduce((s, f) => s + f.total, 0),
  );
  recebido = computed(() =>
    this.fechamentos()
      .filter((f) => f.status === 'PAGO')
      .reduce((s, f) => s + f.total, 0),
  );

  // Soma dos serviços marcados
  subtotal = computed(() =>
    this.servicosCliente()
      .filter((s) => this.selecionados().includes(s.id!))
      .reduce((t, s) => t + (s.valor ?? 0), 0),
  );

  // Ids de todos os serviços que já estão em algum fechamento
  jaCobrados = computed(() => this.fechamentos().flatMap((f) => f.servicoIds));

  constructor() {
    this.api.listarClientes().subscribe((l) => this.clientes.set(l));
    this.carregar();
  }

  carregar() {
    this.api.listarFechamentos().subscribe((l) => this.fechamentos.set(l));
  }

  nomeCliente(id: string): string {
    return this.clientes().find((c) => c.id === id)?.nome ?? 'Cliente';
  }

  // Escolheu o cliente: busca os serviços dele que ainda podem ser cobrados
  escolherCliente() {
    this.selecionados.set([]);
    if (!this.clienteId) {
      this.servicosCliente.set([]);
      return;
    }
    this.api
      .servicosDoCliente(this.clienteId)
      .subscribe((lista) =>
        this.servicosCliente.set(
          lista.filter((s) => s.status !== 'CANCELADO' && !this.jaCobrados().includes(s.id!)),
        ),
      );
  }

  marcar(id: string) {
    this.selecionados.update((l) => (l.includes(id) ? l.filter((x) => x !== id) : [...l, id]));
  }

  gerar() {
    this.erro.set('');
    if (!this.clienteId || this.selecionados().length === 0) {
      this.erro.set('Escolha o cliente e pelo menos um serviço.');
      return;
    }
    this.api
      .gerarFechamento({
        clienteId: this.clienteId,
        servicoIds: this.selecionados(),
        periodo: this.periodo,
        desconto: this.desconto || 0,
      })
      .subscribe({
        next: () => {
          this.mostrar('Fechamento gerado!');
          this.mostrarForm.set(false);
          this.clienteId = '';
          this.servicosCliente.set([]);
          this.desconto = 0;
          this.carregar();
        },
        // Ex.: 409 "Um dos serviços já está em outro fechamento"
        error: (e: HttpErrorResponse) => this.erro.set(e.error?.erro ?? 'Não foi possível gerar.'),
      });
  }

  // Exclui só fechamento pendente (o backend recusa se estiver pago)
  excluir(f: Fechamento) {
    const nome = this.nomeCliente(f.clienteId);
    if (
      !confirm(`Excluir o fechamento de ${nome}? Os serviços voltam a ficar livres para cobrar.`)
    ) {
      return;
    }
    this.api.excluirFechamento(f.id!).subscribe({
      next: () => {
        this.mostrar('Fechamento excluído');
        this.carregar();
      },
      error: (e: HttpErrorResponse) => this.erro.set(e.error?.erro ?? 'Não foi possível excluir'),
    });
  }

  alternarNota(id: string) {
    this.notaAberta.set(this.notaAberta() === id ? null : id);
  }

  // Copia o texto da nota pra colar no site da prefeitura
  copiar(texto: string) {
    navigator.clipboard.writeText(texto);
    this.mostrar('Descrição da nota copiada!');
  }

  pagar(f: Fechamento) {
    this.api.registrarPagamento(f.id!, this.formaPagamento, this.hoje()).subscribe({
      next: () => {
        this.pagandoId.set(null);
        this.mostrar('Pagamento registrado!');
        this.carregar();
      },
      error: (e: HttpErrorResponse) => this.mostrar(e.error?.erro ?? 'Não foi possível registrar.'),
    });
  }

  private mostrar(msg: string) {
    this.aviso.set(msg);
    setTimeout(() => this.aviso.set(''), 2500);
  }

  private hoje(): string {
    const d = new Date();
    return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
  }

  private mesAtual(): string {
    // Ex.: "dezembro de 2026"
    return new Date().toLocaleDateString('pt-BR', { month: 'long', year: 'numeric' });
  }
}
