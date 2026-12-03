import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, OnInit, signal } from '@angular/core';
import {
  AlertController,
  IonButton,
  IonButtons,
  IonChip,
  IonContent,
  IonHeader,
  IonIcon,
  IonMenuButton,
  IonSearchbar,
  IonSelect,
  IonSelectOption,
  IonSpinner,
  IonTitle,
  IonToolbar,
  ModalController,
} from '@ionic/angular';
import { TranslatePipe, TranslateService } from '@ngx-translate/core';
import { addIcons } from 'ionicons';
import { addOutline, banOutline, createOutline, refreshOutline, serverOutline } from 'ionicons/icons';
import { AssetFormComponent } from '../../components/asset-form/asset-form.component';
import { AuthService } from '../../core/services/auth.service';
import { AssetService } from '../../core/services/asset.service';
import { NotificationService } from '../../core/services/notification.service';
import {
  Asset,
  AssetFilters,
  AssetStatus,
  AssetType,
  ASSET_TYPES,
  Environment,
  ENVIRONMENTS,
} from '../../models';

/**
 * CU2 – Asset management. Every role can read; ADMIN and ANALYST can create, edit and deactivate
 * (the buttons are hidden for VIEWER, and the backend returns 403 anyway).
 */
@Component({
  selector: 'app-assets',
  templateUrl: './assets.page.html',
  styleUrls: ['./assets.page.scss'],
  imports: [
    TranslatePipe,
    IonHeader,
    IonToolbar,
    IonButtons,
    IonMenuButton,
    IonTitle,
    IonContent,
    IonButton,
    IonIcon,
    IonSelect,
    IonSelectOption,
    IonSearchbar,
    IonSpinner,
    IonChip,
  ],
})
export class AssetsPage implements OnInit {
  readonly auth = inject(AuthService);
  private readonly assetService = inject(AssetService);
  private readonly modal = inject(ModalController);
  private readonly alert = inject(AlertController);
  private readonly translate = inject(TranslateService);
  private readonly notify = inject(NotificationService);

  readonly types = ASSET_TYPES;
  readonly environments = ENVIRONMENTS;

  readonly assets = signal<Asset[]>([]);
  readonly loading = signal(true);
  readonly loadError = signal(false);
  readonly filters = signal<AssetFilters>({});

  constructor() {
    addIcons({ addOutline, createOutline, banOutline, refreshOutline, serverOutline });
  }

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.loadError.set(false);
    this.assetService.list(this.filters()).subscribe({
      next: (list) => {
        this.assets.set(list);
        this.loading.set(false);
      },
      error: () => {
        this.loading.set(false);
        this.loadError.set(true);
      },
    });
  }

  setFilter(key: keyof AssetFilters, value: unknown): void {
    const v = typeof value === 'string' && value.trim() !== '' ? value : undefined;
    this.filters.update((f) => ({ ...f, [key]: v as AssetType & Environment & AssetStatus & string }));
    this.load();
  }

  clearFilters(): void {
    this.filters.set({});
    this.load();
  }

  hasFilters(): boolean {
    return Object.values(this.filters()).some((v) => v !== undefined);
  }

  async openForm(asset: Asset | null = null): Promise<void> {
    const m = await this.modal.create({
      component: AssetFormComponent,
      componentProps: { asset },
      cssClass: 'form-modal',
    });
    await m.present();
    const { role } = await m.onWillDismiss<Asset>();
    if (role === 'saved') {
      await this.notify.success(asset ? 'assets.updated' : 'assets.created');
      this.load();
    }
  }

  async confirmDeactivate(asset: Asset): Promise<void> {
    const t = (key: string, params?: object) => this.translate.instant(key, params) as string;
    const a = await this.alert.create({
      header: t('assets.deactivateTitle'),
      message: t('assets.deactivateMessage', { name: asset.name }),
      buttons: [
        { text: t('common.cancel'), role: 'cancel' },
        { text: t('assets.deactivate'), role: 'confirm', cssClass: 'alert-danger' },
      ],
    });
    await a.present();
    const { role } = await a.onDidDismiss();
    if (role !== 'confirm') return;

    this.assetService.deactivate(asset.id).subscribe({
      next: () => {
        void this.notify.success('assets.deactivated', { name: asset.name });
        this.load();
      },
      error: (err: unknown) => {
        if (err instanceof HttpErrorResponse && err.status === 409) void this.notify.error('errors.conflict');
      },
    });
  }
}
