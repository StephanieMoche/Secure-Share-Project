package com.example.SecureShareSystem.ipfs;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class PinataClient {

    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${pinata.jwt}")
    private String jwt;

    @Value("${pinata.base-url}")
    private String baseUrl;

    @Value("${pinata.gateway-url}")
    private String gatewayUrl;

    /** Upload file to Pinata */
    public String uploadFile(MultipartFile file) throws IOException {
        String url = baseUrl + "/pinFileToIPFS";

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", jwt);
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        // Build multipart request
        var body = new org.springframework.util.LinkedMultiValueMap<String, Object>();
        body.add("file", new org.springframework.core.io.ByteArrayResource(file.getBytes()) {
            @Override
            public String getFilename() {
                return file.getOriginalFilename();
            }
        });

        HttpEntity<?> requestEntity = new HttpEntity<>(body, headers);
        ResponseEntity<Map> response = restTemplate.postForEntity(url, requestEntity, Map.class);

        if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
            return (String) response.getBody().get("IpfsHash"); // CID
        } else {
            throw new RuntimeException("Failed to upload file to Pinata");
        }
    }

    /** Build gateway URL for download */
    public String buildGatewayUrl(String cid) {
        return gatewayUrl + "/" + cid;
    }

    /** Unpin file from Pinata */
    public void unpinFile(String cid) {
        String url = baseUrl.replace("/pinning", "") + "/pinning/unpin/" + cid;

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", jwt);

        HttpEntity<Void> requestEntity = new HttpEntity<>(headers);
        restTemplate.exchange(url, HttpMethod.DELETE, requestEntity, String.class);
    }

    public byte[] fetchFile(String cid) throws IOException {
        var url = buildGatewayUrl(cid);
        try (var in = new java.net.URL(url).openStream()) {
            return in.readAllBytes();
        }
    }

}