import { Component, input } from '@angular/core';
import { IonContent, IonIcon } from '@ionic/angular';
import { TranslatePipe } from '@ngx-translate/core';
import { addIcons } from 'ionicons';
import { constructOutline } from 'ionicons/icons';
import { PageHeaderComponent } from '../page-header/page-header.component';

/** Page frame (shared header + card) used by the sections that are built in the next phases. */
@Component({
  selector: 'app-page-placeholder',
  templateUrl: './page-placeholder.component.html',
  styleUrls: ['./page-placeholder.component.scss'],
  // display: contents → ion-header/ion-content behave as direct children of the routed .ion-page
  host: { style: 'display: contents' },
  imports: [TranslatePipe, PageHeaderComponent, IonContent, IonIcon],
})
export class PagePlaceholderComponent {
  readonly titleKey = input.required<string>();
  readonly descriptionKey = input.required<string>();
  readonly icon = input('construct-outline');
  readonly headingKey = input('placeholder.title');

  constructor() {
    addIcons({ constructOutline });
  }
}
