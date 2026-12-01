import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Comment, CreateCommentPayload } from './comment';

/** Accès HTTP aux commentaires d’un article (`/api/posts/{id}/comments`). */
@Injectable({ providedIn: 'root' })
export class CommentService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/posts`;

  /**
   * @param postId identifiant de l’article
   * @returns ses commentaires, du plus ancien au plus récent
   */
  listByPost(postId: number): Observable<Comment[]> {
    return this.http.get<Comment[]>(`${this.baseUrl}/${postId}/comments`);
  }

  /**
   * Publie un commentaire pour l’utilisateur connecté.
   * @param postId identifiant de l’article
   * @param payload contenu du commentaire
   * @returns le commentaire créé
   */
  create(postId: number, payload: CreateCommentPayload): Observable<Comment> {
    return this.http.post<Comment>(`${this.baseUrl}/${postId}/comments`, payload);
  }
}
