import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService, Categoria, Opera, messaggioErrore } from './api.service';
import { AuthService } from './auth.service';

@Component({
  selector: 'app-catalogo',
  standalone: true,
  imports: [FormsModule],
  template: `
    <h2>Catalogo opere</h2>
    <div class="card filtri">
      <input [(ngModel)]="q" placeholder="Cerca per titolo o autore" (ngModelChange)="carica()">
      <select [(ngModel)]="filtroCategoria" (ngModelChange)="carica()">
        <option [ngValue]="null">Tutte le categorie</option>
        @for (c of categorie; track c.id) { <option [ngValue]="c.id">{{ c.nome }}</option> }
      </select>
    </div>

    @if (auth.admin()) {
      <div class="card">
        <h3>{{ inModifica ? 'Modifica opera' : 'Nuova opera' }}</h3>
        <label>Titolo</label><input [(ngModel)]="form.titolo">
        <label>Autore</label><input [(ngModel)]="form.autore">
        <label>Anno</label><input [(ngModel)]="form.anno" type="number">
        <label>Categoria</label>
        <select [(ngModel)]="form.categoriaId">
          @for (c of categorie; track c.id) { <option [ngValue]="c.id">{{ c.nome }}</option> }
        </select>
        <label>Descrizione</label><textarea [(ngModel)]="form.descrizione"></textarea>
        <button (click)="salva()">{{ inModifica ? 'Salva modifiche' : 'Aggiungi opera' }}</button>
        @if (inModifica) { <button class="secondario" (click)="annulla()">Annulla</button> }
        <p [class]="isErrore ? 'err' : 'ok'">{{ messaggio }}</p>
      </div>
      <div class="card">
        <h3>Categorie</h3>
        @for (c of categorie; track c.id) {
          <span class="tag">{{ c.nome }} <a href="#" (click)="eliminaCategoria($event, c)" title="Elimina">x</a></span>
        }
        <div class="riga">
          <input [(ngModel)]="nuovaCategoria" placeholder="Nuova categoria">
          <button (click)="aggiungiCategoria()">Aggiungi</button>
        </div>
      </div>
    }

    @for (o of opere; track o.id) {
      <div class="card">
        <strong>{{ o.titolo }}</strong> - {{ o.autore }} ({{ o.anno }}) <span class="tag">{{ o.categoria }}</span>
        <p>{{ o.descrizione }}</p>
        @if (auth.admin()) {
          <div class="azioni">
            <button class="secondario" (click)="modifica(o)">Modifica</button>
            <button class="pericolo" (click)="elimina(o)">Elimina</button>
          </div>
        }
      </div>
    } @empty {
      <p>Nessuna opera trovata.</p>
    }
  `
})
export class CatalogoComponent implements OnInit {
  opere: Opera[] = [];
  categorie: Categoria[] = [];
  q = '';
  filtroCategoria: number | null = null;
  form = this.vuoto();
  inModifica: number | null = null;
  nuovaCategoria = '';
  messaggio = '';
  isErrore = false;

  constructor(private api: ApiService, public auth: AuthService) {}

  ngOnInit() {
    this.caricaCategorie();
    this.carica();
  }

  vuoto() { return { titolo: '', autore: '', anno: 1900, descrizione: '', categoriaId: 0 }; }

  carica() { this.api.getOpere(this.filtroCategoria, this.q).subscribe(o => this.opere = o); }

  caricaCategorie() {
    this.api.getCategorie().subscribe(c => {
      this.categorie = c;
      if (!this.form.categoriaId && c.length) { this.form.categoriaId = c[0].id; }
    });
  }

  salva() {
    const richiesta = this.inModifica
      ? this.api.aggiornaOpera(this.inModifica, this.form)
      : this.api.creaOpera(this.form);
    richiesta.subscribe({
      next: () => {
        const m = this.inModifica ? 'Opera aggiornata' : 'Opera aggiunta';
        this.annulla();
        this.esito(false, m);
        this.carica();
      },
      error: err => this.esito(true, messaggioErrore(err, 'Salvataggio non riuscito'))
    });
  }

  modifica(o: Opera) {
    this.inModifica = o.id;
    this.form = { titolo: o.titolo, autore: o.autore, anno: o.anno, descrizione: o.descrizione, categoriaId: o.categoriaId };
    window.scrollTo({ top: 0 });
  }

  annulla() {
    this.inModifica = null;
    this.form = this.vuoto();
    if (this.categorie.length) { this.form.categoriaId = this.categorie[0].id; }
  }

  elimina(o: Opera) {
    if (!confirm(`Eliminare "${o.titolo}"?`)) { return; }
    this.api.eliminaOpera(o.id).subscribe({
      next: () => { this.esito(false, 'Opera eliminata'); this.carica(); },
      error: err => this.esito(true, messaggioErrore(err, 'Eliminazione non riuscita'))
    });
  }

  aggiungiCategoria() {
    this.api.creaCategoria(this.nuovaCategoria).subscribe({
      next: () => { this.nuovaCategoria = ''; this.caricaCategorie(); this.esito(false, 'Categoria aggiunta'); },
      error: err => this.esito(true, messaggioErrore(err, 'Categoria non valida'))
    });
  }

  eliminaCategoria(ev: Event, c: Categoria) {
    ev.preventDefault();
    this.api.eliminaCategoria(c.id).subscribe({
      next: () => { this.caricaCategorie(); this.esito(false, 'Categoria eliminata'); },
      error: err => this.esito(true, messaggioErrore(err, 'Eliminazione non riuscita'))
    });
  }

  private esito(errore: boolean, m: string) { this.isErrore = errore; this.messaggio = m; }
}
