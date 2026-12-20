import { Injectable, computed, inject, signal } from '@angular/core';
import { HttpClient, HttpHandlerFn, HttpInterceptorFn, HttpRequest } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { Utente } from './api.service';

const CHIAVE = 'museo-auth';

/** Gestisce la sessione: le credenziali (HTTP Basic) restano solo in sessionStorage, mai in localStorage. */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private _utente = signal<Utente | null>(null);
  private _token = signal<string | null>(null);

  readonly utente = this._utente.asReadonly();
  readonly loggato = computed(() => this._utente() !== null);
  readonly admin = computed(() => this._utente()?.ruolo === 'ADMIN');

  constructor(private http: HttpClient, private router: Router) {
    const salvato = sessionStorage.getItem(CHIAVE);
    if (salvato) {
      try {
        const { token, utente } = JSON.parse(salvato);
        this._token.set(token);
        this._utente.set(utente);
      } catch { sessionStorage.removeItem(CHIAVE); }
    }
  }

  get token(): string | null { return this._token(); }

  login(email: string, password: string): Observable<Utente> {
    const token = btoa(unescape(encodeURIComponent(`${email}:${password}`)));
    return this.http.get<Utente>('http://localhost:8080/api/auth/me', {
      headers: { Authorization: `Basic ${token}` }
    }).pipe(tap(utente => {
      this._token.set(token);
      this._utente.set(utente);
      sessionStorage.setItem(CHIAVE, JSON.stringify({ token, utente }));
    }));
  }

  logout(vaiAlLogin = true) {
    this._token.set(null);
    this._utente.set(null);
    sessionStorage.removeItem(CHIAVE);
    if (vaiAlLogin) { this.router.navigate(['/login']); }
  }
}

export const authInterceptor: HttpInterceptorFn = (req: HttpRequest<unknown>, next: HttpHandlerFn) => {
  const auth = inject(AuthService);
  if (auth.token && !req.headers.has('Authorization')) {
    req = req.clone({ setHeaders: { Authorization: `Basic ${auth.token}` } });
  }
  return next(req);
};
