import { Component, computed, inject, OnInit } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { IonButton, IonContent, IonIcon, IonMenu, IonMenuToggle, IonRouterOutlet, IonSplitPane } from '@ionic/angular';
import { TranslatePipe } from '@ngx-translate/core';
import { addIcons } from 'ionicons';
import {
  bugOutline,
  businessOutline,
  cloudUploadOutline,
  logOutOutline,
  serverOutline,
  shieldCheckmarkOutline,
  speedometerOutline,
} from 'ionicons/icons';
import { AuthService } from '../../core/services/auth.service';
import { DashboardService } from '../../core/services/dashboard.service';
import { Role } from '../../models';

interface MenuItem {
  path: string;
  labelKey: string;
  icon: string;
  roles: Role[];
}

const MENU: MenuItem[] = [
  { path: '/dashboard', labelKey: 'menu.dashboard', icon: 'speedometer-outline', roles: ['ADMIN', 'ANALYST', 'VIEWER'] },
  { path: '/vulnerabilities', labelKey: 'menu.vulnerabilities', icon: 'bug-outline', roles: ['ADMIN', 'ANALYST', 'VIEWER'] },
  { path: '/assets', labelKey: 'menu.assets', icon: 'server-outline', roles: ['ADMIN', 'ANALYST', 'VIEWER'] },
  { path: '/providers', labelKey: 'menu.providers', icon: 'business-outline', roles: ['ADMIN', 'ANALYST', 'VIEWER'] },
  { path: '/import', labelKey: 'menu.import', icon: 'cloud-upload-outline', roles: ['ADMIN', 'ANALYST'] },
];

/** Main layout: side menu (filtered by role) with the pending counter and the user card. */
@Component({
  selector: 'app-shell',
  imports: [
    RouterLink,
    RouterLinkActive,
    TranslatePipe,
    IonSplitPane,
    IonMenu,
    IonContent,
    IonMenuToggle,
    IonIcon,
    IonButton,
    IonRouterOutlet,
  ],
  templateUrl: './shell.component.html',
  styleUrls: ['./shell.component.scss'],
})
export class ShellComponent implements OnInit {
  readonly auth = inject(AuthService);
  private readonly dashboard = inject(DashboardService);

  readonly menu = computed(() => MENU.filter((item) => this.auth.hasRole(...item.roles)));

  /** Vulnerabilities still open (GET /api/dashboard/summary → pending). 0 or null hides the badge. */
  readonly pending = this.dashboard.pending;

  /** Initials of the user for the avatar (e.g. "Ana López" → "AL"). */
  readonly initials = computed(() =>
    (this.auth.user()?.fullName ?? '')
      .split(' ')
      .filter((w) => w.length > 0)
      .slice(0, 2)
      .map((w) => w[0].toUpperCase())
      .join(''),
  );

  constructor() {
    addIcons({
      speedometerOutline,
      bugOutline,
      serverOutline,
      businessOutline,
      cloudUploadOutline,
      logOutOutline,
      shieldCheckmarkOutline,
    });
  }

  ngOnInit(): void {
    this.dashboard.refreshPending();
  }

  logout(): void {
    this.auth.logout();
  }
}
