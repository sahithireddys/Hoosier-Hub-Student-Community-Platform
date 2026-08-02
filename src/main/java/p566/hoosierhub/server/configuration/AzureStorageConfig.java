package p566.hoosierhub.server.configuration;

import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.BlobServiceClient;
import com.azure.storage.blob.BlobServiceClientBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AzureStorageConfig {
  @Value("${spring.cloud.azure.storage.connection-string}")
  private String connectionString;

  @Value("${spring.cloud.azure.storage.blob.container-name}")
  private String containerName;

  @Bean
  public BlobContainerClient azureBlobContainerClient() {
    BlobServiceClient blobServiceClient =
        new BlobServiceClientBuilder().connectionString(connectionString).buildClient();

    BlobContainerClient blobContainerClient =
        blobServiceClient.getBlobContainerClient(containerName);
    if (!blobContainerClient.exists()) {
      blobContainerClient.create();
    }
    return blobContainerClient;
  }
}
