import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { ApiService, messaggioErrore } from './api.service';
import { AuthService } from './auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [FormsModule],
  template: `
    <h2>{{ registrazione ? 'Registrazione' : 'Accesso' }}</h2>
    <div class="card">
      @if (registrazione) {
        <label>Nome</label>
        <input [(ngModel)]="nome" name="nome">
      }
      <label>Email</label>
      <input [(ngModel)]="email" type="email" name="email">
      <label>Password</label>
      <input [(ngModel)]="password" type="password" name="password" (keyup.enter)="invia()">
      <button (click)="invia()">{{ registrazione ? 'Registrati' : 'Accedi' }}</button>
      <button class="secondario" (click)="registrazione = !registrazione; messaggio = ''">
        {{ registrazione ? "Ho gia' un account" : 'Crea un account' }}
      </button>
      <p [class]="isErrore ? 'err' : 'ok'">{{ messaggio }}</p>
      <p class="nota">Demo: amministratore <code>admin&#64;museo.it</code> / <code>admin123</code></p>
    </div>
  `
})
export class LoginComponent {
  registrazione = false;
  nome = '';
  email = '';
  password = '';
  messaggio = '';
  isErrore = false;

  constructor(private api: ApiService, private auth: AuthService, private router: Router) {}

  invia() {
    this.messaggio = '';
    if (this.registrazione) {
      this.api.registrazione(this.nome, this.email, this.password).subscribe({
        next: () => this.accedi(),
        error: err => this.errore(messaggioErrore(err, 'Registrazione non riuscita'))
      });
    } else {
      this.accedi();
    }
  }

  private accedi() {
    this.auth.login(this.email, this.password).subscribe({
      next: u => this.router.navigate([u.ruolo === 'ADMIN' ? '/dashboard' : '/eventi']),
      error: () => this.errore('Credenziali non valide')
    });
  }

  private errore(m: string) {
    this.isErrore = true;
    this.messaggio = m;
  }
}
