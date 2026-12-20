import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from './auth.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    <nav>
      <a routerLink="/catalogo" routerLinkActive="active">Catalogo</a>
      <a routerLink="/eventi" routerLinkActive="active">Eventi</a>
      @if (auth.loggato()) {
        <a routerLink="/prenotazioni" routerLinkActive="active">{{ auth.admin() ? 'Prenotazioni' : 'Le mie prenotazioni' }}</a>
        <a routerLink="/feedback" routerLinkActive="active">Feedback</a>
      }
      @if (auth.admin()) {
        <a routerLink="/utenti" routerLinkActive="active">Utenti</a>
        <a routerLink="/dashboard" routerLinkActive="active">Dashboard</a>
      }
      <span class="spazio"></span>
      @if (auth.loggato()) {
        <span class="utente">{{ auth.utente()?.nome }} ({{ auth.utente()?.ruolo }})</span>
        <a href="#" (click)="esci($event)">Esci</a>
      } @else {
        <a routerLink="/login" routerLinkActive="active">Accedi</a>
      }
    </nav>
    <main><router-outlet></router-outlet></main>
  `
})
export class AppComponent {
  constructor(public auth: AuthService) {}

  esci(ev: Event) {
    ev.preventDefault();
    this.auth.logout();
  }
}
