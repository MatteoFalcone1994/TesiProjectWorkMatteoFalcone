import { Component, OnInit } from '@angular/core';
import { ApiService, Statistiche } from './api.service';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  template: `
    <h2>Dashboard</h2>
    @if (stat) {
      <div class="kpi">
        <div class="card"><span>Opere</span><strong>{{ stat.totaleOpere }}</strong></div>
        <div class="card"><span>Utenti</span><strong>{{ stat.totaleUtenti }}</strong></div>
        <div class="card"><span>Prenotazioni</span><strong>{{ stat.totalePrenotazioni }}</strong></div>
        <div class="card"><span>Posti prenotati</span><strong>{{ stat.totalePostiPrenotati }}</strong></div>
        <div class="card"><span>Occupazione media</span><strong>{{ stat.tassoOccupazione }}%</strong></div>
        <div class="card"><span>Feedback</span><strong>{{ stat.totaleFeedback }}</strong></div>
        <div class="card"><span>Voto medio</span><strong>{{ stat.votoMedio }}</strong></div>
      </div>

      <div class="card">
        <h3>Occupazione per evento</h3>
        @for (e of stat.eventi; track e.id) {
          <div class="barra-riga">
            <div class="etichetta">{{ e.titolo }} <span class="nota">({{ e.postiPrenotati }}/{{ e.postiTotali }})</span></div>
            <div class="barra"><div class="riempimento" [style.width.%]="e.occupazione"></div></div>
            <div class="valore">{{ e.occupazione }}%</div>
          </div>
          @if (e.numeroFeedback > 0) {
            <div class="nota sotto">Voto medio {{ e.votoMedio }} su {{ e.numeroFeedback }} feedback</div>
          }
        } @empty { <p>Nessun evento.</p> }
      </div>

      <div class="card">
        <h3>Distribuzione dei voti</h3>
        @for (v of voti; track v) {
          <div class="barra-riga">
            <div class="etichetta">{{ v }} stelle</div>
            <div class="barra"><div class="riempimento oro" [style.width.%]="percentualeVoto(v)"></div></div>
            <div class="valore">{{ stat.distribuzioneVoti[v] }}</div>
          </div>
        }
      </div>

      <div class="card">
        <h3>Prenotazioni per giorno</h3>
        @for (p of stat.prenotazioniPerGiorno; track p.giorno) {
          <div class="barra-riga">
            <div class="etichetta">{{ p.giorno }}</div>
            <div class="barra"><div class="riempimento blu" [style.width.%]="percentualeGiorno(p.posti)"></div></div>
            <div class="valore">{{ p.posti }} posti ({{ p.prenotazioni }})</div>
          </div>
        } @empty { <p>Nessuna prenotazione registrata.</p> }
      </div>
    }
  `
})
export class DashboardComponent implements OnInit {
  stat: Statistiche | null = null;
  voti = [5, 4, 3, 2, 1];

  constructor(private api: ApiService) {}

  ngOnInit() { this.api.getStatistiche().subscribe(s => this.stat = s); }

  percentualeVoto(v: number): number {
    if (!this.stat || this.stat.totaleFeedback === 0) { return 0; }
    return 100 * this.stat.distribuzioneVoti[v] / this.stat.totaleFeedback;
  }

  percentualeGiorno(posti: number): number {
    const max = Math.max(...(this.stat?.prenotazioniPerGiorno.map(p => p.posti) ?? [1]), 1);
    return 100 * posti / max;
  }
}
