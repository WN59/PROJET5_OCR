import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { Header } from './header';

describe('Header', () => {
  let fixture: ComponentFixture<Header>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Header],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(Header);
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(fixture.componentInstance).toBeTruthy();
  });

  it('should toggle mobile menu', () => {
    const cmp = fixture.componentInstance;
    expect(cmp.menuOpen()).toBe(false);
    cmp.toggleMenu();
    expect(cmp.menuOpen()).toBe(true);
    cmp.closeMenu();
    expect(cmp.menuOpen()).toBe(false);
  });
  // Sous jsdom (largeur desktop), la media query masque le menu mobile : le navigateur ignore
  // alors focus(). On vérifie donc l'élément sur lequel focus() est appelé.
  it('focuses the first menu entry when opened and closes on Escape', async () => {
    const focus = jest.spyOn(HTMLElement.prototype, 'focus');
    const button: HTMLButtonElement = fixture.nativeElement.querySelector('.mdd-header__menu-btn');

    button.click();
    await fixture.whenStable();

    expect(button.getAttribute('aria-expanded')).toBe('true');
    expect(button.getAttribute('aria-label')).toBe('Fermer le menu');
    const firstEntry = fixture.nativeElement.querySelector('#mdd-mobile-menu a, #mdd-mobile-menu button');
    expect(focus.mock.contexts.at(-1)).toBe(firstEntry);

    document.dispatchEvent(new KeyboardEvent('keydown', { key: 'Escape' }));
    await fixture.whenStable();

    expect(fixture.nativeElement.querySelector('#mdd-mobile-menu')).toBeNull();
    expect(focus.mock.contexts.at(-1)).toBe(button);
    expect(button.getAttribute('aria-label')).toBe('Ouvrir le menu');
    focus.mockRestore();
  });
});
