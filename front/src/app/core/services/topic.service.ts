import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Topic } from '../models/topic.model';

/**
 * Accès HTTP aux thèmes et abonnements.
 * `environment.apiUrl` vaut `/api` en local (proxy Angular → :8080).
 */
@Injectable({ providedIn: 'root' })
export class TopicService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/topics`;

  /** GET /api/topics */
  list(): Observable<Topic[]> {
    return this.http.get<Topic[]>(this.url);
  }

  /** POST /api/topics/{id}/subscribe */
  subscribe(topicId: number): Observable<Topic> {
    return this.http.post<Topic>(`${this.url}/${topicId}/subscribe`, {});
  }

  /** DELETE /api/topics/{id}/subscribe */
  unsubscribe(topicId: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${topicId}/subscribe`);
  }
}
