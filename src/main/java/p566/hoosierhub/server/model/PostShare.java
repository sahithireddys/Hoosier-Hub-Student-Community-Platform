package p566.hoosierhub.server.model;

import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "post_shares")
public class PostShare extends AbstractPostInteraction {}
