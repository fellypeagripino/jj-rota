import { Injectable, signal } from '@angular/core';

type ModoTema = 'escuro' | 'claro';

// Cuida do tema do sistema: troca e lembra a escolha (localStorage)
@Injectable({ providedIn: 'root' })
export class Tema {
  atual = signal<ModoTema>(this.lerSalvo());

  constructor() {
    this.aplicar(this.atual());
  }

  // Botão do menu chama isso: escuro ↔ claro
  alternar() {
    const novo: ModoTema = this.atual() === 'escuro' ? 'claro' : 'escuro';
    this.atual.set(novo);
    this.aplicar(novo);
    try {
      localStorage.setItem('jjrota-tema', novo);
    } catch {
      // se o navegador bloquear, só não lembra a escolha
    }
  }

  // Coloca ou tira o data-tema="claro" no <html>
  private aplicar(modo: ModoTema) {
    if (modo === 'claro') {
      document.documentElement.dataset['tema'] = 'claro';
    } else {
      delete document.documentElement.dataset['tema'];
    }
  }

  // Lê a escolha salva da última vez (padrão: escuro)
  private lerSalvo(): ModoTema {
    try {
      return localStorage.getItem('jjrota-tema') === 'claro' ? 'claro' : 'escuro';
    } catch {
      return 'escuro';
    }
  }
}
