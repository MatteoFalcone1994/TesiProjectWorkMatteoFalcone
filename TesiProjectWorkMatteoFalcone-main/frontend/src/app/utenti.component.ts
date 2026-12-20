import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService, Utente, messaggioErrore } from './api.service';
import { AuthService } from './auth.service';

@Component({
  selector: 'app-utenti',
  standalone: true,
  imports: [FormsModule],
  template: `
    <h2>Gestione utenti</h2>
    <div class="card">
      <h3>{{ inModifica ? 'Modifica utente' : 'Nuovo utente' }}</h3>
      <label>Nome</label><input [(ngModel)]="form.nome">
      <label>Email</label><input [(ngModel)]="form.email" type="email">
      <label>Ruolo</label>
      <select [(ngModel)]="form.ruolo">
        <option value="VISITATORE">VISITATORE</option>
        <option value="ADMIN">ADMIN</option>
      </select>
      <label>Password {{ inModifica ? '(lasciare vuota per non cambiarla)' : '' }}</label>
      <input [(ngModel)]="form.password" type="password">
      <button (click)="salva()">{{ inModifica ? 'Salva modifiche' : 'Crea utente' }}</button>
      @if (inModifica) { <button class="secondario" (click)="annulla()">Annulla</button> }
      <p [class]="isErrore ? 'err' : 'ok'">{{ messaggio }}</p>
    </div>

    @for (u of utenti; track u.id) {
      <div class="card">
        <strong>{{ u.nome }}</strong> - {{ u.email }} <span class="tag">{{ u.ruolo }}</span>
        <div class="azioni">
          <button class="secondario" (click)="modifica(u)">Modifica</button>
          @if (u.email !== auth.utente()?.email) {
            <button class="pericolo" (click)="elimina(u)">Elimina</button>
          }
        </div>
      </div>
    }
  `
})
export class UtentiComponent implements OnInit {
  utenti: Utente[] = [];
  form = this.vuoto();
  inModifica: number | null = null;
  messaggio = '';
  isErrore = false;

  constructor(private api: ApiService, public auth: AuthService) {}

  ngOnInit() { this.carica(); }

  vuoto() { return { nome: '', email: '', ruolo: 'VISITATORE', password: '' }; }

  carica() { this.api.getUtenti().subscribe(u => this.utenti = u); }

  salva() {
    const corpo = { ...this.form, password: this.form.password || undefined };
    const r = this.inModifica ? this.api.aggiornaUtente(this.inModifica, corpo) : this.api.creaUtente(corpo);
    r.subscribe({
      next: () => {
        const m = this.inModifica ? 'Utente aggiornato' : 'Utente creato';
        this.annulla();
        this.esito(false, m);
        this.carica();
      },
      error: err => this.esito(true, messaggioErrore(err, 'Salvataggio non riuscito'))
    });
  }

  modifica(u: Utente) {
    this.inModifica = u.id;
    this.form = { nome: u.nome, email: u.email, ruolo: u.ruolo, password: '' };
  }

  annulla() {
    this.inModifica = null;
    this.form = this.vuoto();
  }

  elimina(u: Utente) {
    if (!confirm(`Eliminare l'utente ${u.nome}?`)) { return; }
    this.api.eliminaUtente(u.id).subscribe({
      next: () => { this.esito(false, 'Utente eliminato'); this.carica(); },
      error: err => this.esito(true, messaggioErrore(err, 'Eliminazione non riuscita'))
    });
  }

  private esito(errore: boolean, m: string) { this.isErrore = errore; this.messaggio = m; }
}
