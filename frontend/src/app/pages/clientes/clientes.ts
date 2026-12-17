import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { Api } from '../../services/api';
import { Cliente, TipoCliente } from '../../models/modelos';

@Component({
  selector: 'app-clientes',
  imports: [FormsModule],
  templateUrl: './clientes.html',
  styleUrl: './clientes.scss',
})
export class Clientes {
  private api = inject(Api);

  clientes = signal<Cliente[]>([]);
  busca = signal('');
  mostrarForm = signal(false);
  erro = signal('');
  aviso = signal('');
  editandoId = signal<string | null>(null);
  salvando = signal(false); // trava o botão enquanto envia (evita cadastro duplicado)

  tipos: { valor: TipoCliente; nome: string }[] = [
    { valor: 'ORGAO_PUBLICO', nome: 'Órgão público' },
    { valor: 'COMERCIO', nome: 'Comércio' },
    { valor: 'EVENTO', nome: 'Evento' },
    { valor: 'FAMILIA', nome: 'Família' },
    { valor: 'FUNERARIA', nome: 'Funerária' },
  ];

  form = this.formVazio();

  constructor() {
    this.carregar();
  }

  carregar() {
    this.api.listarClientes().subscribe((lista) => this.clientes.set(lista));
  }

  // Filtra a lista pelo que foi digitado na busca (nome ou cidade)
  filtrados(): Cliente[] {
    const termo = this.busca().toLowerCase().trim();
    if (!termo) return this.clientes();
    return this.clientes().filter(
      (c) => c.nome.toLowerCase().includes(termo) || (c.cidade ?? '').toLowerCase().includes(termo),
    );
  }

  nomeTipo(tipo: TipoCliente): string {
    return this.tipos.find((t) => t.valor === tipo)?.nome ?? tipo;
  }

  // Iniciais pro avatar (ex.: "Loja Exemplo" → "LE")
  iniciais(nome: string): string {
    return nome
      .split(' ')
      .filter((p) => p)
      .slice(0, 2)
      .map((p) => p[0].toUpperCase())
      .join('');
  }
  // Botão "+ Novo cliente": abre o formulário vazio
  abrirNovo() {
    this.form = this.formVazio();
    this.editandoId.set(null);
    this.erro.set('');
    this.mostrarForm.set(!this.mostrarForm());
  }

  // Abre o WhatsApp com a mensagem e o link do comprovante do cliente
  enviarLink(c: Cliente) {
    const link = `${window.location.origin}/c/${c.tokenAcesso}`;
    const texto =
      `Olá, ${c.nome}! Aqui você acompanha os serviços de carro de som ` +
      `da JJ Publicidade: ${link}`;
    // Tira tudo que não é número do telefone e põe o 55 do Brasil
    const numero = '55' + (c.telefone ?? '').replace(/\D/g, '');
    window.open(`https://wa.me/${numero}?text=${encodeURIComponent(texto)}`, '_blank');
  }

  // Lápis: abre o formulário já preenchido com os dados do cliente
  editar(c: Cliente) {
    this.form = { ...c };
    this.editandoId.set(c.id!);
    this.erro.set('');
    this.mostrarForm.set(true);
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }
  salvar() {
    if (this.salvando()) return; // já está enviando: ignora o segundo clique
    this.erro.set('');
    if (!this.form.nome.trim() || !this.form.telefone.trim()) {
      this.erro.set('Preencha nome e telefone.');
      return;
    }
    const id = this.editandoId();
    // Se tem id, é edição (PUT); se não, é cadastro novo (POST)
    const pedido = id
      ? this.api.atualizarCliente(id, this.form)
      : this.api.cadastrarCliente(this.form);

    this.salvando.set(true);
    pedido.subscribe({
      next: () => {
        this.salvando.set(false);
        this.aviso.set(id ? 'Cliente atualizado!' : 'Cliente cadastrado!');
        this.form = this.formVazio();
        this.editandoId.set(null);
        this.mostrarForm.set(false);
        this.carregar();
        setTimeout(() => this.aviso.set(''), 2500);
      },
      error: (e: HttpErrorResponse) => {
        this.salvando.set(false);
        this.erro.set(e.error?.erro ?? 'Não foi possível salvar.');
      },
    });
  }

  inativar(c: Cliente) {
    if (!confirm(`Inativar "${c.nome}"? Ele some da lista, mas o histórico continua guardado.`))
      return;
    this.api.inativarCliente(c.id!).subscribe(() => {
      this.aviso.set('Cliente inativado.');
      this.carregar();
      setTimeout(() => this.aviso.set(''), 2500);
    });
  }

  private formVazio(): Cliente {
    return { nome: '', tipo: 'COMERCIO', cpfCnpj: '', telefone: '', cidade: 'Areial' };
  }
}
