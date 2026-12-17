import { AfterViewInit, Component, ElementRef, OnDestroy, inject, signal, viewChild } from '@angular/core';
import { Router } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { Api } from '../../services/api';

@Component({
  selector: 'app-login',
  imports: [],
  templateUrl: './login.html',
  styleUrl: './login.scss',
})
export class Login implements AfterViewInit, OnDestroy {
  private api = inject(Api);

  // ===== Estado da tela (signals) =====
  mostrarSenha = signal(false);
  carregando = signal(false);
  erroEmail = signal(false);
  erroSenha = signal(false);
  erroLogin = signal(''); // mensagem quando e-mail/senha não conferem

  // pega o <canvas #ondas> do HTML
  private canvas = viewChild<ElementRef<HTMLCanvasElement>>('ondas');
  private animacao = 0;
  private ajustarTamanho = () => {};

  constructor(private router: Router) {}

  alternarSenha() {
    this.mostrarSenha.update(v => !v);
  }

  entrar(email: string, senha: string) {
    this.erroEmail.set(!email.trim());
    this.erroSenha.set(!senha.trim());
    this.erroLogin.set('');
    if (this.erroEmail() || this.erroSenha()) return;

    this.carregando.set(true);
    // Login de verdade: o backend confere e devolve a chave (token)
    this.api.login(email.trim(), senha).subscribe({
      next: r => {
        localStorage.setItem('jjrota-token', r.token);
        this.router.navigate(['/agenda']);
      },
      error: (e: HttpErrorResponse) => {
        this.carregando.set(false);
        this.erroLogin.set(
          e.status === 401
            ? 'E-mail ou senha inválidos'
            : 'Servidor iniciando. Aguarde alguns segundos e tente de novo.',
        );
      },
    });
  }

  // ===== Ondas sonoras do fundo =====
  ngAfterViewInit() {
    const c = this.canvas()!.nativeElement;
    const ctx = c.getContext('2d')!;
    const ondas = [
      { amp: .10, freq: 1.6, vel: .6,  cor: 'rgba(80,130,255,.40)',  larg: 2 },
      { amp: .07, freq: 2.4, vel: -.9, cor: 'rgba(111,155,255,.22)', larg: 1.5 },
      { amp: .12, freq: 1.1, vel: .4,  cor: 'rgba(255,255,255,.10)', larg: 1.2 },
      { amp: .05, freq: 3.2, vel: 1.2, cor: 'rgba(255,255,255,.10)', larg: 1 },
      { amp: .09, freq: 2.0, vel: -.5, cor: 'rgba(47,107,255,.25)',  larg: 1 },
    ];

    this.ajustarTamanho = () => {
      c.width = innerWidth * devicePixelRatio;
      c.height = innerHeight * devicePixelRatio;
    };
    this.ajustarTamanho();
    addEventListener('resize', this.ajustarTamanho);

    const desenhar = (tempo: number) => {
      const t = tempo / 1000, W = c.width, H = c.height, meio = H * 0.8;
      ctx.clearRect(0, 0, W, H);
      for (const o of ondas) {
        ctx.beginPath();
        ctx.lineWidth = o.larg * devicePixelRatio;
        ctx.strokeStyle = o.cor;
        for (let x = 0; x <= W; x += 4) {
          const p = x / W;
          const envelope = Math.sin(p * Math.PI);      // mais forte no meio
          const pulso = 0.75 + 0.25 * Math.sin(t * 1.3); // "respira" como som
          const y = meio + Math.sin(p * o.freq * Math.PI * 2 + t * o.vel)
                         * Math.sin(p * 7 + t * o.vel * .7) * H * o.amp * envelope * pulso;
          x ? ctx.lineTo(x, y) : ctx.moveTo(x, y);
        }
        ctx.stroke();
      }
      this.animacao = requestAnimationFrame(desenhar);
    };
    this.animacao = requestAnimationFrame(desenhar);
  }

  ngOnDestroy() {
    cancelAnimationFrame(this.animacao);
    removeEventListener('resize', this.ajustarTamanho);
  }
}
