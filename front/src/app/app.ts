import { ChangeDetectionStrategy, Component, OnInit, inject } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { AuthService } from './auth/auth-service';

/**
 * Composant racine : affiche la page courante et restaure la session au démarrage.
 */
@Component({
  selector: 'app-root',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [RouterOutlet],
  templateUrl: './app.html',
  styleUrl: './app.scss',
})
export class App implements OnInit {
  private readonly auth = inject(AuthService);

  /** Recharge le profil si un jeton est conservé (connexion persistante entre les visites). */
  ngOnInit(): void {
    this.auth.restoreSession();
  }
}
