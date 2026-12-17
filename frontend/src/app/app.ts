import { Component, inject, signal } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { Tema } from './services/tema';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet],
  templateUrl: './app.html',
  styleUrl: './app.scss'


})
export class App {
  protected readonly title = signal('frontend');

private tema = inject(Tema);

}
