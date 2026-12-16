import { Component, inject, signal } from '@angular/core';
import { CurrencyPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { Api } from '../../services/api';
import { Cliente, Servico, TipoServico } from '../../models/modelos';

@Component({
  selector: 'app-novo-pedido',
  imports: [FormsModule, CurrencyPipe],
  templateUrl: './novo-pedido.html',
  styleUrl: './novo-pedido.scss',
})
export class NovoPedido {
  private api = inject(Api);
  private router = inject(Router);

  clientes = signal<Cliente[]>([]);
  enviando = signal(false);
  erro = signal('');
  sucesso = signal('');

  tipos: { valor: TipoServico; nome: string }[] = [
    { valor: 'COMERCIAL', nome: 'Comercial' },
    { valor: 'UTILIDADE_PUBLICA', nome: 'Utilidade pública' },
    { valor: 'EVENTO', nome: 'Evento' },
    { valor: 'FALECIMENTO', nome: 'Falecimento' },
  ];

  // Os campos do formulário (ligados com ngModel)
  form = {
    clienteId: '',
    solicitanteNome: '',
    solicitanteSetor: '',
    tipo: 'COMERCIAL' as TipoServico,
    descricao: '',
    cidade: 'Areial',
    data: '',
    hora: '08:00',
    horasContratadas: 2,
    usarPacote: false,
  };

  constructor() {
    this.api.listarClientes().subscribe((lista) => this.clientes.set(lista));
  }

  // RN05: preço cheio da tabela (sempre R$ 60/h)
  precoTabela(): number {
    return 60;
  }

  // Pacote: desconto só pra quem fecha mais horas
  precoPacote(h: number): number | null {
    if (h <= 5) return null;
    if (h <= 9) return 50;
    if (h <= 14) return 45;
    return 40;
  }

  // Preço por hora que vale agora (cheio ou pacote)
  precoHora(): number {
    const pacote = this.precoPacote(this.form.horasContratadas);
    return this.form.usarPacote && pacote ? pacote : this.precoTabela();
  }

  valorTotal(): number {
    return this.precoHora() * this.form.horasContratadas;
  }

  // Contador de horas (botões − e +)
  mudarHoras(qtd: number) {
    const novo = this.form.horasContratadas + qtd;
    this.form.horasContratadas = Math.min(30, Math.max(1, novo));
    // Mudou as horas: o pacote sai (só aplica se clicar de novo)
    this.form.usarPacote = false;
  }

  salvar() {
    this.erro.set('');
    this.sucesso.set('');
    if (!this.form.clienteId || !this.form.data || !this.form.hora || !this.form.cidade) {
      this.erro.set('Preencha cliente, data, hora e cidade.');
      return;
    }

    const servico: Servico = {
      clienteId: this.form.clienteId,
      solicitanteNome: this.form.solicitanteNome,
      solicitanteSetor: this.form.solicitanteSetor,
      tipo: this.form.tipo,
      descricao: this.form.descricao,
      cidade: this.form.cidade,
      dataHora: `${this.form.data}T${this.form.hora}:00`,
      horasContratadas: this.form.horasContratadas,
      valor: this.form.usarPacote ? this.valorTotal() : undefined,
    };

    this.enviando.set(true);
    this.api.registrarServico(servico).subscribe({
      next: () => {
        this.enviando.set(false);
        this.sucesso.set('Pedido agendado! Indo para a agenda…');
        setTimeout(() => this.router.navigate(['/agenda']), 1200);
      },
      error: (e: HttpErrorResponse) => {
        this.enviando.set(false);
        // Mostra a mensagem que o backend mandou (ex.: "Horário ocupado...")
        this.erro.set(e.error?.erro ?? 'Não foi possível salvar o pedido.');
      },
    });
  }
}
