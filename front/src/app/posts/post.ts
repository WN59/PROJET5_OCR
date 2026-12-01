/** Article tel que renvoyé par l’API (auteur et thème dénormalisés pour l’affichage). */
export interface Post {
  id: number;
  title: string;
  content: string;
  topicId: number;
  topicName: string;
  authorId: number;
  authorUsername: string;
  createdAt: string;
}

/** Données de création d’un article ; auteur et date sont fixés par le serveur. */
export interface CreatePostPayload {
  title: string;
  content: string;
  topicId: number;
}
