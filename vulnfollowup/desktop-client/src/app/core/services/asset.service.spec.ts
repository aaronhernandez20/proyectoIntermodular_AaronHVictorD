import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { environment } from '../../../environments/environment';
import { AssetService } from './asset.service';

describe('AssetService', () => {
  let service: AssetService;
  let http: HttpTestingController;
  const url = `${environment.apiUrl}/assets`;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    service = TestBed.inject(AssetService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('lists assets sending only the filters that have a value', () => {
    service.list({ type: 'API', environment: undefined, owner: '  pagos ', status: undefined }).subscribe();
    const req = http.expectOne((r) => r.url === url);
    expect(req.request.method).toBe('GET');
    expect(req.request.params.keys().sort()).toEqual(['owner', 'type']);
    expect(req.request.params.get('owner')).toBe('pagos');
    req.flush([]);
  });

  it('creates an asset with POST', () => {
    const body = { name: 'Servidor de backups', type: 'SERVER' as const, owner: 'Sistemas', environment: 'PRODUCTION' as const, exposure: 'INTERNAL' as const };
    service.create(body).subscribe();
    const req = http.expectOne(url);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(body);
    req.flush({});
  });

  it('updates with PUT sending the version (optimistic locking)', () => {
    service
      .update(5, { name: 'x', type: 'API', owner: 'y', environment: 'TEST', exposure: 'INTERNET', status: 'ACTIVE', version: 3 })
      .subscribe();
    const req = http.expectOne(`${url}/5`);
    expect(req.request.method).toBe('PUT');
    expect(req.request.body.version).toBe(3);
    req.flush({});
  });

  it('deactivates with PATCH /deactivate and no body', () => {
    service.deactivate(7).subscribe();
    const req = http.expectOne(`${url}/7/deactivate`);
    expect(req.request.method).toBe('PATCH');
    expect(req.request.body).toBeNull();
    req.flush({});
  });
});
