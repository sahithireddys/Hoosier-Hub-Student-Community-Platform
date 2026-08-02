package p566.hoosierhub.server.service;

import java.util.List;
import org.springframework.stereotype.Service;
import p566.hoosierhub.server.model.PostShare;
import p566.hoosierhub.server.repository.PostShareRepository;

@Service
public class ShareService {

  private final PostShareRepository repository;

  public ShareService(PostShareRepository repository) {
    this.repository = repository;
  }

  public void sharePost(String postId, String userId) {
    if (!repository.existsByPostIdAndUserId(postId, userId)) {
      PostShare share = new PostShare();
      share.setPostId(postId);
      share.setUserId(userId);
      repository.save(share);
    }
  }

  public List<PostShare> getSharesByPostId(String postId) {
    return repository.findByPostId(postId);
  }
}
