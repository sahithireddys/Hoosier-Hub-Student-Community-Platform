package p566.hoosierhub.server.service.feed;

import java.util.List;
import java.util.Map;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import p566.hoosierhub.server.repository.PostRepository;
import p566.hoosierhub.server.service.media.MediaService;

@Service
public class FeedService {
  private final PostRepository postRepository;
  private final MediaService mediaService;

  public FeedService(PostRepository postRepository, MediaService mediaService) {
    this.postRepository = postRepository;
    this.mediaService = mediaService;
  }

  public List<Map<String, String>> getPostsFeed(int page, int size) {
    return postRepository.findAllByOrderByCreatedDesc(PageRequest.of(page, size)).stream()
        .map(
            post ->
                Map.of(
                    "postId",
                    post.getPostId(),
                    "content",
                    post.getContent(),
                    "imageURL",
                    post.getImageBlobRef() == null
                        ? ""
                        : mediaService.getMediaURL(post.getImageBlobRef()),
                    "username",
                    post.getUser().getUsername()))
        .toList();
  }
}
