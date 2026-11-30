export interface Comment {
  id: number;
  content: string;
  postId: number;
  authorId: number;
  authorUsername: string;
  createdAt: string;
}

export interface CreateCommentPayload {
  content: string;
}
