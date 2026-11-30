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

export interface CreatePostPayload {
  title: string;
  content: string;
  topicId: number;
}
