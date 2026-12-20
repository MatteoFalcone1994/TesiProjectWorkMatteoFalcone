import { Routes } from '@angular/router';
import { CatalogoComponent } from './catalogo.component';
import { EventiComponent } from './eventi.component';
import { FeedbackComponent } from './feedback.component';
import { DashboardComponent } from './dashboard.component';
import { LoginComponent } from './login.component';
import { PrenotazioniComponent } from './prenotazioni.component';
import { UtentiComponent } from './utenti.component';
import { adminGuard, loggatoGuard } from './guards';

export const routes: Routes = [
  { path: '', redirectTo: 'catalogo', pathMatch: 'full' },
  { path: 'login', component: LoginComponent },
  { path: 'catalogo', component: CatalogoComponent },
  { path: 'eventi', component: EventiComponent },
  { path: 'prenotazioni', component: PrenotazioniComponent, canActivate: [loggatoGuard] },
  { path: 'feedback', component: FeedbackComponent, canActivate: [loggatoGuard] },
  { path: 'utenti', component: UtentiComponent, canActivate: [adminGuard] },
  { path: 'dashboard', component: DashboardComponent, canActivate: [adminGuard] },
  { path: '**', redirectTo: 'catalogo' }
];
