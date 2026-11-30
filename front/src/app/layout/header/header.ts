import {
  ChangeDetectionStrategy,
  Component,
  ElementRef,
  effect,
  inject,
  signal,
  viewChild,
} from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { NgOptimizedImage } from '@angular/common';
import { AuthService } from '../../auth/auth-service';

@Component({
  selector: 'app-header',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [RouterLink, RouterLinkActive, NgOptimizedImage],
  templateUrl: './header.html',
  styleUrl: './header.scss',
  host: { '(document:keydown.escape)': 'onEscape()' },
})
export class Header {
  protected readonly auth = inject(AuthService);
  private readonly menuButton = viewChild.required<ElementRef<HTMLButtonElement>>('menuButton');
  private readonly drawerNav = viewChild<ElementRef<HTMLElement>>('drawerNav');

  readonly menuOpen = signal(false);

  constructor() {
    // Accessibilité clavier : dès que le menu mobile est affiché, le focus y entre.
    effect(() => {
      this.drawerNav()?.nativeElement.querySelector<HTMLElement>('a, button')?.focus();
    });
  }

  toggleMenu(): void {
    if (this.menuOpen()) {
      this.closeMenu();
      return;
    }
    this.menuOpen.set(true);
  }

  closeMenu(): void {
    this.menuOpen.set(false);
  }

  /** Échap ferme le menu et rend le focus au bouton qui l'a ouvert. */
  protected onEscape(): void {
    if (!this.menuOpen()) {
      return;
    }
    this.closeMenu();
    this.menuButton().nativeElement.focus();
  }

  protected logout(): void {
    this.closeMenu();
    this.auth.logout();
  }
}
