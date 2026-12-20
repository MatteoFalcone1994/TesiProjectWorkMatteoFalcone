import { Component, OnInit } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService, Evento, Feedback, messaggioErrore } from './api.service';
import { AuthService } from './auth.service';

@Component({
  selector: 'app-feedback',
  standalone: true,
  imports: [FormsModule, DatePipe],
  template: `
    <h2>Feedback</h2>
    <div class="card">
      <p class="nota">Il feedback sara' registrato a nome di {{ auth.utente()?.nome }}.</p>
      <label>Evento (facoltativo)</label>
      <select [(ngModel)]="eventoId">
        <option [ngValue]="null">Valutazione generale del museo</option>
        @for (e of eventi; track e.id) { <option [ngValue]="e.id">{{ e.titolo }}</option> }
      </select>
      <label>Voto (1-5)</label>
      <input [(ngModel)]="voto" type="number" min="1" max="5">
      <label>Commento</label>
      <textarea [(ngModel)]="commento"></textarea>
      <button (click)="invia()">Invia</button>
      <p [class]="isErrore ? 'err' : 'ok'">{{ messaggio }}</p>
    </div>

    @if (auth.admin()) {
      <h3>Feedback ricevuti</h3>
      @for (f of feedback; track f.id) {
        <div class="card">
          <strong>{{ f.nome }}</strong> - voto {{ f.voto }}/5
          @if (f.eventoTitolo) { <span class="tag">{{ f.eventoTitolo }}</span> }
          <p>{{ f.commento }}</p>
          <span class="nota">{{ f.creatoIl | date:'dd/MM/yyyy HH:mm' }}</span>
        </div>
      } @empty {
        <p>Nessun feedback ricevuto.</p>
      }
    }
  `
})
export class FeedbackComponent implements OnInit {
  feedback: Feedback[] = [];
  eventi: Evento[] = [];
  eventoId: number | null = null;
  voto = 5;
  commento = '';
  messaggio = '';
  isErrore = false;

  constructor(private api: ApiService, public auth: AuthService) {}

  ngOnInit() {
    this.api.getEventi().subscribe(e => this.eventi = e);
    this.carica();
  }

  carica() {
    if (this.auth.admin()) { this.api.getFeedback().subscribe(f => this.feedback = f); }
  }

  invia() {
    this.api.inviaFeedback({ eventoId: this.eventoId, voto: this.voto, commento: this.commento }).subscribe({
      next: () => {
        this.isErrore = false;
        this.messaggio = 'Grazie per il feedback!';
        this.commento = '';
        this.carica();
      },
      error: err => {
        this.isErrore = true;
        this.messaggio = messaggioErrore(err, "Errore durante l'invio");
      }
    });
  }
}
