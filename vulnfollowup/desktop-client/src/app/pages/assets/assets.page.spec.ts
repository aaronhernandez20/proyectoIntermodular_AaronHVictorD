import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { provideIonicAngular } from '@ionic/angular';
import { provideTranslateService } from '@ngx-translate/core';
import { environment } from '../../../environments/environment';
import { AuthService } from '../../core/services/auth.service';
import { Asset } from '../../models';
import { AssetsPage } from './assets.page';

const ASSETS: Asset[] = [
  { id: 1, name: 'API de pagos', type: 'API', owner: 'Equipo Pagos', environment: 'PRODUCTION', status: 'ACTIVE',
    exposure: 'INTERNET', providerId: null, providerName: null, version: 0, createdAt: '', updatedAt: '' },
  { id: 2, name: 'Entorno QA', type: 'SERVER', owner: 'Equipo QA', environment: 'TEST', status: 'INACTIVE',
    exposure: 'INTERNAL', providerId: null, providerName: null, version: 1, createdAt: '', updatedAt: '' },
];

function setup(canEdit: boolean) {
  TestBed.configureTestingModule({
    imports: [AssetsPage],
    providers: [
      provideRouter([]),
      provideHttpClient(),
      provideHttpClientTesting(),
      provideIonicAngular(),
      provideTranslateService(),
      { provide: AuthService, useValue: { canEdit: signal(canEdit) } },
    ],
  });
  const fixture = TestBed.createComponent(AssetsPage);
  fixture.detectChanges();
  const http = TestBed.inject(HttpTestingController);
  http.expectOne(`${environment.apiUrl}/assets`).flush(ASSETS);
  fixture.detectChanges();
  return { fixture, el: fixture.nativeElement as HTMLElement, http };
}

describe('AssetsPage (CU2)', () => {
  it('shows one table row per asset returned by the API', () => {
    const { el } = setup(true);
    const rows = el.querySelectorAll('tbody tr');
    expect(rows.length).toBe(2);
    expect(rows[0].textContent).toContain('API de pagos');
  });

  it('ANALYST/ADMIN see the "new" button and the row actions; only active assets can be deactivated', () => {
    const { el } = setup(true);
    expect(el.querySelector('.new-btn')).not.toBeNull();
    const rows = el.querySelectorAll('tbody tr');
    expect(rows[0].querySelectorAll('td.cell-actions ion-button').length).toBe(2); // edit + deactivate
    expect(rows[1].querySelectorAll('td.cell-actions ion-button').length).toBe(1); // inactive: only edit
  });

  it('VIEWER does not see any create/edit/deactivate button', () => {
    const { el } = setup(false);
    expect(el.querySelector('.new-btn')).toBeNull();
    expect(el.querySelectorAll('td.cell-actions').length).toBe(0);
  });

  it('computes the KPI cards from the whole inventory', () => {
    const { fixture } = setup(true);
    const k = fixture.componentInstance.kpis();
    expect(k.total).toBe(2);
    expect(k.active).toBe(1);
    expect(k.internet).toBe(1);
    expect(k.production).toBe(1);
    expect(k.withProvider).toBe(0);
  });

  it('sends the selected filter to the API', () => {
    const { fixture, http } = setup(true);
    fixture.componentInstance.setFilter('type', 'API');
    const req = http.expectOne((r) => r.url === `${environment.apiUrl}/assets`);
    expect(req.request.params.get('type')).toBe('API');
    req.flush([]);
  });

  it('the status segment "Todos" removes the status filter', () => {
    const { fixture, http } = setup(true);
    fixture.componentInstance.setStatus('INACTIVE');
    http.expectOne((r) => r.params.get('status') === 'INACTIVE').flush([]);
    fixture.componentInstance.setStatus('ALL');
    const req = http.expectOne((r) => r.url === `${environment.apiUrl}/assets`);
    expect(req.request.params.has('status')).toBe(false);
    req.flush([]);
  });
});
