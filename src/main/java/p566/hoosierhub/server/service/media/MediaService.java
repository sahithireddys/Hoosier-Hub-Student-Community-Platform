package p566.hoosierhub.server.service.media;

import com.azure.storage.blob.BlobClient;
import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.sas.BlobSasPermission;
import com.azure.storage.blob.sas.BlobServiceSasSignatureValues;
import java.io.IOException;
import java.time.OffsetDateTime;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class MediaService {
  private final BlobContainerClient blobContainerClient;

  public MediaService(BlobContainerClient blobContainerClient) {
    this.blobContainerClient = blobContainerClient;
  }

  public String getMediaURL(String mediaBlobRef) {
    BlobClient blobClient = blobContainerClient.getBlobClient(mediaBlobRef);
    BlobSasPermission permissions = new BlobSasPermission().setReadPermission(true);
    OffsetDateTime expirationTime = OffsetDateTime.now().plusDays(1);
    BlobServiceSasSignatureValues sasSignatureValues =
        new BlobServiceSasSignatureValues(expirationTime, permissions);
    String sasToken = blobClient.generateSas(sasSignatureValues);
    return blobClient.getBlobUrl() + "?" + sasToken;
  }

  public String uploadMedia(String fileName, MultipartFile file, String directoryName)
      throws IOException, IllegalArgumentException {
    String fileExtension =
        Objects.requireNonNull(file.getOriginalFilename())
            .substring(file.getOriginalFilename().lastIndexOf("."));
    String blobName = directoryName + "/" + fileName + fileExtension;
    if (file.isEmpty()) {
      throw new IllegalArgumentException("File is empty");
    }
    BlobClient blobClient = blobContainerClient.getBlobClient(blobName);
    blobClient.upload(file.getInputStream(), file.getSize(), true);
    return blobName;
  }

  public void deleteMedia(String mediaBlobRef) {
    BlobClient blobClient = blobContainerClient.getBlobClient(mediaBlobRef);
    if (blobClient.exists()) {
      blobClient.delete();
    }
  }
}
