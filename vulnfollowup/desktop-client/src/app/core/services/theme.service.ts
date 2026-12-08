import { DOCUMENT } from '@angular/common';
import { inject, Injectable, signal } from '@angular/core';

const STORAGE_KEY = 'vfu.dark';

/**
 * Light / dark mode (pattern seen in class): adds or removes the `ion-palette-dark` class on <html>.
 * The choice is saved in localStorage; the first time it follows the operating system preference.
 */
@Injectable({ providedIn: 'root' })
export class ThemeService {
  private readonly document = inject(DOCUMENT);

  readonly isDark = signal(false);

  init(): void {
    let saved: string | null = null;
    try {
      saved = localStorage.getItem(STORAGE_KEY);
    } catch {
      /* storage not available */
    }
    const prefersDark =
      typeof window.matchMedia === 'function' && window.matchMedia('(prefers-color-scheme: dark)').matches;
    this.apply(saved !== null ? saved === 'true' : prefersDark);
  }

  toggle(): void {
    this.apply(!this.isDark());
    try {
      localStorage.setItem(STORAGE_KEY, String(this.isDark()));
    } catch {
      /* storage not available */
    }
  }

  private apply(dark: boolean): void {
    this.isDark.set(dark);
    this.document.documentElement.classList.toggle('ion-palette-dark', dark);
  }
}
