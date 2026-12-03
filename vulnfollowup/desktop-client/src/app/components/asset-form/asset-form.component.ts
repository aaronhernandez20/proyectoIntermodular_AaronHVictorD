import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, Input, OnInit, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import {
  IonButton,
  IonButtons,
  IonContent,
  IonHeader,
  IonInput,
  IonNote,
  IonSelect,
  IonSelectOption,
  IonSpinner,
  IonTitle,
  IonToolbar,
  ModalController,
} from '@ionic/angular';
import { TranslatePipe } from '@ngx-translate/core';
import { AssetService } from '../../core/services/asset.service';
import {
  ApiError,
  Asset,
  ASSET_TYPES,
  AssetStatus,
  AssetType,
  Environment,
  ENVIRONMENTS,
  Exposure,
  EXPOSURES,
} from '../../models';

type FieldName = 'name' | 'type' | 'owner' | 'environment' | 'exposure' | 'status' | 'providerName';

/**
 * Create / edit form of an asset (CU2), opened as an Ionic modal.
 * The modal sends the request itself, so it can show the backend errors next to each field.
 * Closes with role 'saved' and the saved asset.
 */
@Component({
  selector: 'app-asset-form',
  templateUrl: './asset-form.component.html',
  styleUrls: ['./asset-form.component.scss'],
  imports: [
    ReactiveFormsModule,
    TranslatePipe,
    IonHeader,
    IonToolbar,
    IonTitle,
    IonButtons,
    IonButton,
    IonContent,
    IonInput,
    IonSelect,
    IonSelectOption,
    IonNote,
    IonSpinner,
  ],
})
export class AssetFormComponent implements OnInit {
  /** Asset to edit, or null to create a new one (passed with componentProps). */
  @Input() asset: Asset | null = null;

  private readonly fb = inject(NonNullableFormBuilder);
  private readonly assets = inject(AssetService);
  private readonly modal = inject(ModalController);

  readonly types = ASSET_TYPES;
  readonly environments = ENVIRONMENTS;
  readonly exposures = EXPOSURES;

  readonly saving = signal(false);
  readonly submitted = signal(false);
  /** Translation key or backend message shown above the buttons. */
  readonly formError = signal<string | null>(null);
  /** Field errors returned by the backend (400 → "fields"). */
  readonly serverErrors = signal<Partial<Record<FieldName, string>>>({});

  readonly form = this.fb.group({
    name: ['', [Validators.required, Validators.maxLength(120)]],
    type: ['' as AssetType | '', Validators.required],
    owner: ['', [Validators.required, Validators.maxLength(100)]],
    environment: ['' as Environment | '', Validators.required],
    exposure: ['INTERNAL' as Exposure, Validators.required],
    status: ['ACTIVE' as AssetStatus],
    providerName: ['', Validators.maxLength(120)],
  });

  get isEdit(): boolean {
    return this.asset !== null;
  }

  ngOnInit(): void {
    if (this.asset) {
      const a = this.asset;
      this.form.patchValue({
        name: a.name,
        type: a.type,
        owner: a.owner,
        environment: a.environment,
        exposure: a.exposure,
        status: a.status,
        providerName: a.providerName ?? '',
      });
    }
  }

  /** Error visible once the field has been touched or after pressing Save. */
  showError(field: FieldName): boolean {
    const c = this.form.controls[field];
    return (c.invalid && (c.touched || this.submitted())) || !!this.serverErrors()[field];
  }

  cancel(): void {
    void this.modal.dismiss(null, 'cancel');
  }

  save(): void {
    this.submitted.set(true);
    this.formError.set(null);
    this.serverErrors.set({});
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.getRawValue();
    const request$ = this.asset
      ? this.assets.update(this.asset.id, {
          name: v.name.trim(),
          type: v.type as AssetType,
          owner: v.owner.trim(),
          environment: v.environment as Environment,
          exposure: v.exposure,
          status: v.status,
          version: this.asset.version,
        })
      : this.assets.create({
          name: v.name.trim(),
          type: v.type as AssetType,
          owner: v.owner.trim(),
          environment: v.environment as Environment,
          exposure: v.exposure,
          providerName: v.providerName.trim() || null,
        });

    this.saving.set(true);
    request$.subscribe({
      next: (saved) => {
        this.saving.set(false);
        void this.modal.dismiss(saved, 'saved');
      },
      error: (err: unknown) => {
        this.saving.set(false);
        this.handleError(err);
      },
    });
  }

  private handleError(err: unknown): void {
    if (!(err instanceof HttpErrorResponse)) {
      this.formError.set('errors.server');
      return;
    }
    const body = err.error as Partial<ApiError> | null;
    if (err.status === 400) {
      this.serverErrors.set((body?.fields ?? {}) as Partial<Record<FieldName, string>>);
      this.formError.set(body?.message ?? 'errors.validation');
    } else if (err.status === 409) {
      // Edit: someone saved first (optimistic locking). Create: duplicate name.
      this.formError.set(this.isEdit ? 'errors.conflict' : (body?.message ?? 'assets.duplicate'));
    } else if (err.status !== 0 && err.status !== 401 && err.status !== 403) {
      this.formError.set(body?.message ?? 'errors.server');
    }
  }
}
