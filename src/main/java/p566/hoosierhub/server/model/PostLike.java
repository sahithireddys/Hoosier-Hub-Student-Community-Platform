package p566.hoosierhub.server.model;

import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "post_likes")
public class PostLike extends AbstractPostInteraction {}
