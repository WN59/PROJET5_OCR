/** Commentaire tel que renvoyé par l'API. */
export interface Comment {
  id: number;
  content: string;
  postId: number;
  authorId: number;
  authorUsername: string;
  createdAt: string;
}

/** Données de création d'un commentaire ; auteur et date sont fixés par le serveur. */
export interface CreateCommentPayload {
  content: string;
}
