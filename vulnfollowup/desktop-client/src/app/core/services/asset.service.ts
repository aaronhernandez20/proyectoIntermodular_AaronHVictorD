import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Asset, AssetFilters, AssetRequest, AssetUpdateRequest } from '../../models';

/**
 * Access to /api/assets (docs/api/README.md, section 3).
 * Roles are checked by the backend: VIEWER can only read; ADMIN and ANALYST can write.
 */
@Injectable({ providedIn: 'root' })
export class AssetService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/assets`;

  /** GET /api/assets with the optional filters (empty values are not sent). */
  list(filters: AssetFilters = {}): Observable<Asset[]> {
    let params = new HttpParams();
    for (const [key, value] of Object.entries(filters)) {
      if (value !== undefined && value !== null && String(value).trim() !== '') {
        params = params.set(key, String(value).trim());
      }
    }
    return this.http.get<Asset[]>(this.url, { params });
  }

  get(id: number): Observable<Asset> {
    return this.http.get<Asset>(`${this.url}/${id}`);
  }

  /** POST /api/assets → 201. A duplicate name returns 409. */
  create(body: AssetRequest): Observable<Asset> {
    return this.http.post<Asset>(this.url, body);
  }

  /** PUT /api/assets/{id} with the version read in the GET (optimistic locking → 409 if outdated). */
  update(id: number, body: AssetUpdateRequest): Observable<Asset> {
    return this.http.put<Asset>(`${this.url}/${id}`, body);
  }

  /** PATCH /api/assets/{id}/deactivate: assets are never deleted, they become INACTIVE. */
  deactivate(id: number): Observable<Asset> {
    return this.http.patch<Asset>(`${this.url}/${id}/deactivate`, null);
  }
}
