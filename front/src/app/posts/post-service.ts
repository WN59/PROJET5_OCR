import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { CreatePostPayload, Post } from './post';

/** Ordre du fil : `desc` = plus récent d’abord, `asc` = plus ancien d’abord. */
export type FeedSort = 'asc' | 'desc';

/** Accès HTTP aux articles et au fil d’actualité (`/api/posts`). */
@Injectable({ providedIn: 'root' })
export class PostService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/posts`;

  /** @returns tous les articles, du plus récent au plus ancien */
  list(): Observable<Post[]> {
    return this.http.get<Post[]>(this.url);
  }

  /** Fil d’actualité : articles des thèmes abonnés. */
  feed(sort: FeedSort = 'desc'): Observable<Post[]> {
    const params = new HttpParams().set('sort', sort);
    return this.http.get<Post[]>(`${this.url}/feed`, { params });
  }

  /**
   * @param id identifiant de l’article
   * @returns l’article (erreur 404 s’il n’existe pas)
   */
  getById(id: number): Observable<Post> {
    return this.http.get<Post>(`${this.url}/${id}`);
  }

  /**
   * Publie un article pour l’utilisateur connecté.
   * @param payload thème, titre et contenu
   * @returns l’article créé
   */
  create(payload: CreatePostPayload): Observable<Post> {
    return this.http.post<Post>(this.url, payload);
  }
}
