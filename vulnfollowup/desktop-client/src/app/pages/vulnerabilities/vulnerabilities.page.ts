import { Component, inject } from '@angular/core';
import { IonIcon } from '@ionic/angular';
import { TranslatePipe } from '@ngx-translate/core';
import { addIcons } from 'ionicons';
import { bugOutline, informationCircleOutline } from 'ionicons/icons';
import { PagePlaceholderComponent } from '../../components/page-placeholder/page-placeholder.component';
import { DashboardService } from '../../core/services/dashboard.service';

/**
 * Vulnerability list, filters, form and remediation (final phase, CU3-CU5).
 * For now it shows the placeholder plus the real number of pending vulnerabilities
 * (the same value as the badge of the side menu), so the badge is not confusing.
 */
@Component({
  selector: 'app-vulnerabilities',
  templateUrl: './vulnerabilities.page.html',
  styleUrls: ['./vulnerabilities.page.scss'],
  imports: [PagePlaceholderComponent, TranslatePipe, IonIcon],
})
export class VulnerabilitiesPage {
  readonly pending = inject(DashboardService).pending;

  constructor() {
    addIcons({ bugOutline, informationCircleOutline });
  }
}
