package p566.hoosierhub.server.service;

import java.util.List;
import org.springframework.stereotype.Service;
import p566.hoosierhub.server.model.PostLike;
import p566.hoosierhub.server.repository.PostLikeRepository;

@Service
public class LikeService {

  private final PostLikeRepository repository;

  public LikeService(PostLikeRepository repository) {
    this.repository = repository;
  }

  public void likePost(String postId, String userId) {
    if (!repository.existsByPostIdAndUserId(postId, userId)) {
      PostLike like = new PostLike();
      like.setPostId(postId);
      like.setUserId(userId);
      repository.save(like);
    }
  }

  public List<PostLike> getLikesByPostId(String postId) {
    return repository.findByPostId(postId);
  }
}
