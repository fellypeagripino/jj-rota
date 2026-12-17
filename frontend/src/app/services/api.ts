import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Cliente, Comprovante, Fechamento, FormaPagamento, Servico } from '../models/modelos';

@Injectable({ providedIn: 'root' })
export class Api {
  private http = inject(HttpClient);
  // No PC usa o backend local; na internet usa o backend do Render
  private url =
    window.location.hostname === 'localhost'
      ? 'http://localhost:8080/api'
      : 'https://jj-rota.onrender.com/api';

  // ===== Login =====
  login(email: string, senha: string): Observable<{ token: string }> {
    return this.http.post<{ token: string }>(`${this.url}/auth/login`, { email, senha });
  }

  // ===== Clientes =====
  listarClientes(): Observable<Cliente[]> {
    return this.http.get<Cliente[]>(`${this.url}/clientes`);
  }

  cadastrarCliente(cliente: Cliente): Observable<Cliente> {
    return this.http.post<Cliente>(`${this.url}/clientes`, cliente);
  }
  inativarCliente(id: string): Observable<void> {
    return this.http.delete<void>(`${this.url}/clientes/${id}`);
  }
  atualizarCliente(id: string, cliente: Cliente): Observable<Cliente> {
    return this.http.put<Cliente>(`${this.url}/clientes/${id}`, cliente);
  }
  // ===== Serviços =====
  agenda(inicio: string, fim?: string): Observable<Servico[]> {
    let params = new HttpParams().set('inicio', inicio);
    if (fim) params = params.set('fim', fim);
    return this.http.get<Servico[]>(`${this.url}/servicos`, { params });
  }

  registrarServico(servico: Servico): Observable<Servico> {
    return this.http.post<Servico>(`${this.url}/servicos`, servico);
  }
  servicosDoCliente(clienteId: string): Observable<Servico[]> {
    return this.http.get<Servico[]>(`${this.url}/servicos/cliente/${clienteId}`);
  }

  // ===== Saídas do carro (com localização do GPS) =====
  iniciarSaida(
    servicoId: string,
    dados: { turno: 'MANHA' | 'TARDE'; latitude?: number; longitude?: number; rua?: string },
  ): Observable<Servico> {
    return this.http.post<Servico>(`${this.url}/servicos/${servicoId}/saidas`, dados);
  }

  finalizarSaida(
    servicoId: string,
    dados: { latitude?: number; longitude?: number },
  ): Observable<Servico> {
    return this.http.patch<Servico>(`${this.url}/servicos/${servicoId}/saidas/finalizar`, dados);
  }

  // ===== Fechamentos =====
  listarFechamentos(): Observable<Fechamento[]> {
    return this.http.get<Fechamento[]>(`${this.url}/fechamentos`);
  }

  excluirFechamento(id: string) {
    return this.http.delete<void>(`${this.url}/fechamentos/${id}`);
  }

  // ===== Público (link do cliente) =====
  comprovante(token: string): Observable<Comprovante> {
    return this.http.get<Comprovante>(`${this.url}/publico/${token}`);
  }

  gerarFechamento(pedido: {
    clienteId: string;
    servicoIds: string[];
    periodo: string;
    desconto: number;
  }): Observable<Fechamento> {
    return this.http.post<Fechamento>(`${this.url}/fechamentos`, pedido);
  }

  registrarPagamento(id: string, forma: FormaPagamento, data: string): Observable<Fechamento> {
    return this.http.patch<Fechamento>(`${this.url}/fechamentos/${id}/pagamento`, { forma, data });
  }
}
