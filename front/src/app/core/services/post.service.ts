import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { CreatePostPayload, Post } from '../models/post.model';

export type FeedSort = 'asc' | 'desc';

@Injectable({ providedIn: 'root' })
export class PostService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/posts`;

  list(): Observable<Post[]> {
    return this.http.get<Post[]>(this.url);
  }

  /** Fil d’actualité : articles des thèmes abonnés. */
  feed(sort: FeedSort = 'desc'): Observable<Post[]> {
    const params = new HttpParams().set('sort', sort);
    return this.http.get<Post[]>(`${this.url}/feed`, { params });
  }

  getById(id: number): Observable<Post> {
    return this.http.get<Post>(`${this.url}/${id}`);
  }

  create(payload: CreatePostPayload): Observable<Post> {
    return this.http.post<Post>(this.url, payload);
  }
}
