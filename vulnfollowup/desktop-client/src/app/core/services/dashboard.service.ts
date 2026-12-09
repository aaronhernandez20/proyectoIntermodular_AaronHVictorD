import { HttpClient } from '@angular/common/http';
import { inject, Injectable, signal } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { DashboardSummary } from '../../models';

/** Access to /api/dashboard (docs/api/README.md, section 5). */
@Injectable({ providedIn: 'root' })
export class DashboardService {
  private readonly http = inject(HttpClient);

  /**
   * Vulnerabilities still open (OPEN + PENDING_REMEDIATION), from the summary.
   * Shared by the side menu badge and the Vulnerabilities page. null = not loaded or error.
   */
  readonly pending = signal<number | null>(null);

  /** GET /api/dashboard/summary (any role). */
  summary(): Observable<DashboardSummary> {
    return this.http.get<DashboardSummary>(`${environment.apiUrl}/dashboard/summary`);
  }

  /** Reloads the pending counter. */
  refreshPending(): void {
    this.summary().subscribe({
      next: (s) => this.pending.set(s.pending ?? 0),
      error: () => this.pending.set(null),
    });
  }
}
