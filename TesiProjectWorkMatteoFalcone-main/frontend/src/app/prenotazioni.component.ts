import { Component, OnInit } from '@angular/core';
import { DatePipe } from '@angular/common';
import { ApiService, Prenotazione, messaggioErrore } from './api.service';
import { AuthService } from './auth.service';

@Component({
  selector: 'app-prenotazioni',
  standalone: true,
  imports: [DatePipe],
  template: `
    <h2>{{ auth.admin() ? 'Tutte le prenotazioni' : 'Le mie prenotazioni' }}</h2>
    <p [class]="isErrore ? 'err' : 'ok'">{{ messaggio }}</p>
    @for (p of prenotazioni; track p.id) {
      <div class="card">
        <strong>{{ p.eventoTitolo }}</strong> - {{ p.numeroPosti }} posti<br>
        @if (auth.admin()) { {{ p.nome }} ({{ p.email }})<br> }
        <span class="nota">Registrata il {{ p.creataIl | date:'dd/MM/yyyy HH:mm' }}</span>
        <div class="azioni"><button class="pericolo" (click)="annulla(p)">Annulla prenotazione</button></div>
      </div>
    } @empty {
      <p>Nessuna prenotazione.</p>
    }
  `
})
export class PrenotazioniComponent implements OnInit {
  prenotazioni: Prenotazione[] = [];
  messaggio = '';
  isErrore = false;

  constructor(private api: ApiService, public auth: AuthService) {}

  ngOnInit() { this.carica(); }

  carica() {
    const r = this.auth.admin() ? this.api.tuttePrenotazioni() : this.api.miePrenotazioni();
    r.subscribe(p => this.prenotazioni = p);
  }

  annulla(p: Prenotazione) {
    if (!confirm('Annullare la prenotazione?')) { return; }
    this.api.annullaPrenotazione(p.id).subscribe({
      next: () => { this.isErrore = false; this.messaggio = 'Prenotazione annullata'; this.carica(); },
      error: err => { this.isErrore = true; this.messaggio = messaggioErrore(err, 'Annullamento non riuscito'); }
    });
  }
}
