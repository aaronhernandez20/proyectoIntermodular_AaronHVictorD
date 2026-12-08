import { Component, inject, input } from '@angular/core';
import { IonButton, IonButtons, IonHeader, IonIcon, IonMenuButton, IonToolbar } from '@ionic/angular';
import { TranslatePipe } from '@ngx-translate/core';
import { addIcons } from 'ionicons';
import { languageOutline, moonOutline, sunnyOutline } from 'ionicons/icons';
import { LanguageService } from '../../core/services/language.service';
import { ThemeService } from '../../core/services/theme.service';

/**
 * Header shared by every page: menu button (mobile), breadcrumb + title,
 * language and light/dark buttons, and a slot for the page's own actions.
 */
@Component({
  selector: 'app-page-header',
  templateUrl: './page-header.component.html',
  // display: contents → ion-header behaves as a direct child of the routed .ion-page
  host: { style: 'display: contents' },
  imports: [TranslatePipe, IonHeader, IonToolbar, IonButtons, IonMenuButton, IonButton, IonIcon],
})
export class PageHeaderComponent {
  readonly lang = inject(LanguageService);
  readonly theme = inject(ThemeService);

  /** Translation key of the page title. */
  readonly titleKey = input.required<string>();

  constructor() {
    addIcons({ languageOutline, moonOutline, sunnyOutline });
  }
}
