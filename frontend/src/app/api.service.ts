import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Categoria { id: number; nome: string; }
export interface Opera {
  id: number; titolo: string; autore: string; anno: number; descrizione: string;
  categoriaId: number; categoria: string;
}
export interface OperaRequest {
  titolo: string; autore: string; anno: number; descrizione: string; categoriaId: number;
}
export interface Evento { id: number; titolo: string; data: string; postiTotali: number; postiDisponibili: number; }
export interface EventoRequest { titolo: string; data: string; postiTotali: number; }
export interface Prenotazione {
  id: number; eventoId: number; eventoTitolo: string; nome: string; email: string;
  numeroPosti: number; creataIl: string;
}
export interface Feedback {
  id: number; nome: string; voto: number; commento: string; eventoId: number | null;
  eventoTitolo: string | null; creatoIl: string;
}
export interface FeedbackRequest { eventoId: number | null; voto: number; commento: string; }
export interface Utente { id: number; nome: string; email: string; ruolo: 'VISITATORE' | 'ADMIN'; }
export interface UtenteRequest { nome: string; email: string; ruolo: string; password?: string; }
export interface EventoStat {
  id: number; titolo: string; data: string; postiTotali: number; postiPrenotati: number;
  occupazione: number; votoMedio: number; numeroFeedback: number;
}
export interface Statistiche {
  totaleOpere: number; totaleUtenti: number; totaleEventi: number; totalePrenotazioni: number;
  totalePostiPrenotati: number; totaleFeedback: number; votoMedio: number; tassoOccupazione: number;
  eventi: EventoStat[];
  distribuzioneVoti: Record<string, number>;
  prenotazioniPerGiorno: { giorno: string; prenotazioni: number; posti: number }[];
}

@Injectable({ providedIn: 'root' })
export class ApiService {
  private base = 'http://localhost:8080/api';

  constructor(private http: HttpClient) {}

  // autenticazione
  registrazione(nome: string, email: string, password: string): Observable<Utente> {
    return this.http.post<Utente>(`${this.base}/auth/registrazione`, { nome, email, password });
  }

  // catalogo
  getOpere(categoriaId?: number | null, q?: string): Observable<Opera[]> {
    let params = new HttpParams();
    if (categoriaId) { params = params.set('categoriaId', categoriaId); }
    if (q) { params = params.set('q', q); }
    return this.http.get<Opera[]>(`${this.base}/opere`, { params });
  }
  creaOpera(o: OperaRequest): Observable<Opera> { return this.http.post<Opera>(`${this.base}/opere`, o); }
  aggiornaOpera(id: number, o: OperaRequest): Observable<Opera> { return this.http.put<Opera>(`${this.base}/opere/${id}`, o); }
  eliminaOpera(id: number): Observable<void> { return this.http.delete<void>(`${this.base}/opere/${id}`); }
  getCategorie(): Observable<Categoria[]> { return this.http.get<Categoria[]>(`${this.base}/categorie`); }
  creaCategoria(nome: string): Observable<Categoria> { return this.http.post<Categoria>(`${this.base}/categorie`, { nome }); }
  eliminaCategoria(id: number): Observable<void> { return this.http.delete<void>(`${this.base}/categorie/${id}`); }

  // eventi e prenotazioni
  getEventi(): Observable<Evento[]> { return this.http.get<Evento[]>(`${this.base}/eventi`); }
  creaEvento(e: EventoRequest): Observable<Evento> { return this.http.post<Evento>(`${this.base}/eventi`, e); }
  aggiornaEvento(id: number, e: EventoRequest): Observable<Evento> { return this.http.put<Evento>(`${this.base}/eventi/${id}`, e); }
  eliminaEvento(id: number): Observable<void> { return this.http.delete<void>(`${this.base}/eventi/${id}`); }
  prenota(eventoId: number, numeroPosti: number): Observable<Prenotazione> {
    return this.http.post<Prenotazione>(`${this.base}/prenotazioni`, { eventoId, numeroPosti });
  }
  miePrenotazioni(): Observable<Prenotazione[]> { return this.http.get<Prenotazione[]>(`${this.base}/prenotazioni/mie`); }
  tuttePrenotazioni(): Observable<Prenotazione[]> { return this.http.get<Prenotazione[]>(`${this.base}/prenotazioni`); }
  annullaPrenotazione(id: number): Observable<void> { return this.http.delete<void>(`${this.base}/prenotazioni/${id}`); }

  // feedback
  getFeedback(): Observable<Feedback[]> { return this.http.get<Feedback[]>(`${this.base}/feedback`); }
  inviaFeedback(f: FeedbackRequest): Observable<Feedback> { return this.http.post<Feedback>(`${this.base}/feedback`, f); }

  // utenti
  getUtenti(): Observable<Utente[]> { return this.http.get<Utente[]>(`${this.base}/utenti`); }
  creaUtente(u: UtenteRequest): Observable<Utente> { return this.http.post<Utente>(`${this.base}/utenti`, u); }
  aggiornaUtente(id: number, u: UtenteRequest): Observable<Utente> { return this.http.put<Utente>(`${this.base}/utenti/${id}`, u); }
  eliminaUtente(id: number): Observable<void> { return this.http.delete<void>(`${this.base}/utenti/${id}`); }

  // dashboard
  getStatistiche(): Observable<Statistiche> { return this.http.get<Statistiche>(`${this.base}/statistiche`); }
}

export function messaggioErrore(err: any, predefinito: string): string {
  return err?.error?.errore ?? predefinito;
}
