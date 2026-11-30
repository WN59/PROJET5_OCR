import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { CreatePostPayload, Post } from '../models/post.model';

@Injectable({ providedIn: 'root' })
export class PostService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/posts`;

  list(): Observable<Post[]> {
    return this.http.get<Post[]>(this.url);
  }

  getById(id: number): Observable<Post> {
    return this.http.get<Post>(`${this.url}/${id}`);
  }

  create(payload: CreatePostPayload): Observable<Post> {
    return this.http.post<Post>(this.url, payload);
  }
}
