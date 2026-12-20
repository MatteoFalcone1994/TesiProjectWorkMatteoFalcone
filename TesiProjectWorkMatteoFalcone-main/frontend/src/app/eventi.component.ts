import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ApiService, Evento, messaggioErrore } from './api.service';
import { AuthService } from './auth.service';

@Component({
  selector: 'app-eventi',
  standalone: true,
  imports: [FormsModule, RouterLink],
  template: `
    <h2>Eventi e prenotazioni</h2>
    @for (e of eventi; track e.id) {
      <div class="card">
        <strong>{{ e.titolo }}</strong> - {{ e.data }}<br>
        Posti disponibili: {{ e.postiDisponibili }} / {{ e.postiTotali }}
        @if (auth.admin()) {
          <div class="azioni">
            <button class="secondario" (click)="modifica(e)">Modifica</button>
            <button class="pericolo" (click)="elimina(e)">Elimina</button>
          </div>
        }
      </div>
    }

    @if (auth.admin()) {
      <div class="card">
        <h3>{{ inModifica ? 'Modifica evento' : 'Nuovo evento' }}</h3>
        <label>Titolo</label><input [(ngModel)]="form.titolo">
        <label>Data</label><input [(ngModel)]="form.data" type="date">
        <label>Posti totali</label><input [(ngModel)]="form.postiTotali" type="number" min="1">
        <button (click)="salva()">{{ inModifica ? 'Salva modifiche' : 'Crea evento' }}</button>
        @if (inModifica) { <button class="secondario" (click)="annulla()">Annulla</button> }
        <p [class]="isErroreAdmin ? 'err' : 'ok'">{{ messaggioAdmin }}</p>
      </div>
    }

    <h3>Prenota</h3>
    @if (auth.loggato()) {
      <div class="card">
        <label>Evento</label>
        <select [(ngModel)]="eventoId">
          @for (e of eventi; track e.id) { <option [ngValue]="e.id">{{ e.titolo }}</option> }
        </select>
        <p class="nota">Prenotazione a nome di {{ auth.utente()?.nome }} ({{ auth.utente()?.email }})</p>
        <label>Numero posti</label>
        <input [(ngModel)]="numeroPosti" type="number" min="1">
        <button (click)="prenota()">Prenota</button>
        <p [class]="isErrore ? 'err' : 'ok'">{{ messaggio }}</p>
      </div>
    } @else {
      <div class="card">Per prenotare occorre <a routerLink="/login">accedere o registrarsi</a>.</div>
    }
  `
})
export class EventiComponent implements OnInit {
  eventi: Evento[] = [];
  eventoId: number | null = null;
  numeroPosti = 1;
  messaggio = '';
  isErrore = false;
  form = { titolo: '', data: '', postiTotali: 20 };
  inModifica: number | null = null;
  messaggioAdmin = '';
  isErroreAdmin = false;

  constructor(private api: ApiService, public auth: AuthService) {}

  ngOnInit() { this.carica(); }

  carica() {
    this.api.getEventi().subscribe(e => {
      this.eventi = e;
      if (this.eventoId === null && e.length > 0) { this.eventoId = e[0].id; }
    });
  }

  prenota() {
    if (this.eventoId === null) { return; }
    this.api.prenota(this.eventoId, this.numeroPosti).subscribe({
      next: () => {
        this.isErrore = false;
        this.messaggio = 'Prenotazione effettuata!';
        this.carica();
      },
      error: err => {
        this.isErrore = true;
        this.messaggio = messaggioErrore(err, 'Errore durante la prenotazione');
      }
    });
  }

  salva() {
    const r = this.inModifica ? this.api.aggiornaEvento(this.inModifica, this.form) : this.api.creaEvento(this.form);
    r.subscribe({
      next: () => {
        const m = this.inModifica ? 'Evento aggiornato' : 'Evento creato';
        this.annulla();
        this.esitoAdmin(false, m);
        this.carica();
      },
      error: err => this.esitoAdmin(true, messaggioErrore(err, 'Salvataggio non riuscito'))
    });
  }

  modifica(e: Evento) {
    this.inModifica = e.id;
    this.form = { titolo: e.titolo, data: e.data, postiTotali: e.postiTotali };
  }

  annulla() {
    this.inModifica = null;
    this.form = { titolo: '', data: '', postiTotali: 20 };
  }

  elimina(e: Evento) {
    if (!confirm(`Eliminare "${e.titolo}"?`)) { return; }
    this.api.eliminaEvento(e.id).subscribe({
      next: () => { this.esitoAdmin(false, 'Evento eliminato'); this.carica(); },
      error: err => this.esitoAdmin(true, messaggioErrore(err, 'Eliminazione non riuscita'))
    });
  }

  private esitoAdmin(errore: boolean, m: string) { this.isErroreAdmin = errore; this.messaggioAdmin = m; }
}
