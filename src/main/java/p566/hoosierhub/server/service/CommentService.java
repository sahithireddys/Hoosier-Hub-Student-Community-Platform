package p566.hoosierhub.server.service;

import java.util.List;
import org.springframework.stereotype.Service;
import p566.hoosierhub.server.model.PostComment;
import p566.hoosierhub.server.repository.PostCommentRepository;

@Service
public class CommentService {

  private final PostCommentRepository repository;

  public CommentService(PostCommentRepository repository) {
    this.repository = repository;
  }

  public void commentOnPost(String postId, String userId, String content) {
    PostComment comment = new PostComment();
    comment.setPostId(postId);
    comment.setUserId(userId);
    comment.setContent(content);
    repository.save(comment);
  }

  public List<PostComment> getCommentsByPostId(String postId) {
    return repository.findByPostId(postId);
  }
}
