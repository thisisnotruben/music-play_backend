package rarlog.me.backend.service;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import io.minio.GetObjectArgs;
import io.minio.GetObjectResponse;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.errors.MinioException;

@Service
public class StorageService {

    private final String bucketName;
    private final MinioClient client;

    public StorageService(String url, String accessKey, String secretKey, String regionName, String bucketName) {
        this.bucketName = bucketName;
        this.client = MinioClient.builder()
                .endpoint(url)
                .region(regionName)
                .credentials(accessKey, secretKey)
                .build();
    }

    public byte[] uploadPlaylistCover(String coverPath, MultipartFile file) {
        try (InputStream inputStream = new BufferedInputStream(file.getInputStream())) {
            client.putObject(PutObjectArgs.builder()
                    .bucket(bucketName)
                    .object(coverPath)
                    .contentType(file.getContentType())
                    .stream(inputStream, file.getSize(), -1L)
                    .build());
            return inputStream.readAllBytes();
        } catch (IOException | MinioException _) {
        }
        return new byte[] {};
    }

    public void deletePlaylistCover(String coverPath) {
        try {
            client.removeObject(RemoveObjectArgs.builder()
                    .bucket(bucketName)
                    .object(coverPath)
                    .build());
        } catch (MinioException _) {
        }
    }

    public byte[] getPlaylistCover(String coverPath) {
        try (GetObjectResponse response = client.getObject(GetObjectArgs.builder()
                .bucket(bucketName)
                .object(coverPath)
                .build())) {
            return response.readAllBytes();
        } catch (MinioException | IOException _) {
            return  new byte[] {};
        }
    }
}
