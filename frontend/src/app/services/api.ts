import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Cliente, Servico } from '../models/modelos';

@Injectable({ providedIn: 'root' })
export class Api {
  private http = inject(HttpClient);
  private url = 'http://localhost:8080/api';

  // ===== Clientes =====
  listarClientes(): Observable<Cliente[]> {
    return this.http.get<Cliente[]>(`${this.url}/clientes`);
  }

  cadastrarCliente(cliente: Cliente): Observable<Cliente> {
    return this.http.post<Cliente>(`${this.url}/clientes`, cliente);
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
}
