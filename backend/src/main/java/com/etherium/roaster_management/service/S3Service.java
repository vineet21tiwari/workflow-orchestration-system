package com.etherium.roaster_management.service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;


import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;
import java.util.UUID;

@Service
public class S3Service {

    private final String bucketName = "roastermgr-bucket-prd";
    private final S3Client s3Client;
    private final S3Presigner presigner;

    public S3Service(
            @Value("${aws.accessKey}") String accessKey,
            @Value("${aws.secretKey}") String secretKey,
            @Value("${aws.region}") String region
    ) {
        AwsBasicCredentials credentials = AwsBasicCredentials.create(accessKey, secretKey);

        this.s3Client = S3Client.builder()
                .region(Region.of(region))
                .credentialsProvider(StaticCredentialsProvider.create(credentials))
                .build();

        this.presigner = S3Presigner.builder()
                .region(Region.of(region))
                .credentialsProvider(StaticCredentialsProvider.create(credentials))
                .build();
    }


    // Method to upload a file to S3
    public String uploadToS3(MultipartFile file, String folderName) throws IOException {
        String fileName = folderName + "/" + UUID.randomUUID() + "_" + file.getOriginalFilename();

        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(fileName)
                .contentType(file.getContentType())
                .build();

        s3Client.putObject(putObjectRequest, RequestBody.fromInputStream(file.getInputStream(), file.getSize()));

        return fileName; // Return the S3 object key (not the full URL)
    }

    // Method to generate a presigned URL
    public String generatePresignedUrl(String objectKey) {
        GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                .bucket(bucketName)
                .key(objectKey)
                .build();

        GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                .getObjectRequest(getObjectRequest)
                .signatureDuration(Duration.ofMinutes(60)) // Presigned URL is valid for 60 minutes
                .build();

        return presigner.presignGetObject(presignRequest).url().toString();
    }

    public void  deleteFromS3(String fileUrl) {
        // Extract the key part of the URL
        String bucketKey;

        try {
            // Parse the URL and extract the key
            URL url = new URL(fileUrl);
            bucketKey = url.getPath().substring(1); // Remove leading "/"
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("Invalid file URL: " + fileUrl, e);
        }

        // Ensure the key contains expected prefixes
        if (!(bucketKey.startsWith("certificates/") || bucketKey.startsWith("profile-photos/"))) {
            throw new IllegalArgumentException("Invalid file URL: Missing expected prefix in " + fileUrl);
        }

        // Perform the delete operation
        s3Client.deleteObject(DeleteObjectRequest.builder()
                .bucket(bucketName)
                .key(bucketKey)
                .build());
    }



}
