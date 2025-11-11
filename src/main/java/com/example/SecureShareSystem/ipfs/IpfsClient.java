package com.example.SecureShareSystem.ipfs;

import com.example.SecureShareSystem.util.MultipartInputStreamFileResource;
import io.jsonwebtoken.io.IOException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class IpfsClient {

    private final RestTemplate restTemplate;

    @Value("${ipfs.api.url:http://127.0.0.1:5001/api/v0}")
    private String ipfsApiUrl;

    /**
     * Upload file to IPFS (returns CID)
     */
    public String uploadFile(MultipartFile file) throws IOException, java.io.IOException {
        String url = ipfsApiUrl + "/add?pin=true";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();

        // Create resource separately (propagates IOException properly)
        MultipartInputStreamFileResource resource =
                new MultipartInputStreamFileResource(file.getInputStream(), file.getOriginalFilename());
        body.add("file", resource);

        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

        ResponseEntity<Map> response = restTemplate.postForEntity(url, requestEntity, Map.class);

        Object hash = (response.getBody() != null) ? response.getBody().get("Hash") : null;
        if (hash == null && response.getBody() != null && response.getBody().get("Cid") instanceof Map cidMap) {
            hash = cidMap.get("/");
        }
        if (hash == null) {
            throw new IOException("Failed to upload file to IPFS. Response: " + response);
        }

        String cid = response.getBody().get("Hash").toString();
        log.info("Uploaded file [{}] to IPFS. CID={}", file.getOriginalFilename(), cid);

        return cid;
    }


    /**
     * Fetch file from IPFS (returns raw bytes)
     */
    public byte[] fetchFile(String cid) throws IOException {
        // Add CID as query param, just like your working curl command
        String url = ipfsApiUrl + "/cat?arg=" + URLEncoder.encode(cid, StandardCharsets.UTF_8);

        try {
            HttpHeaders headers = new HttpHeaders();
            // no need to set Content-Type for this POST

            HttpEntity<Void> request = new HttpEntity<>(headers);

            // Use POST (GET was giving you 405)
            ResponseEntity<byte[]> response =
                    restTemplate.postForEntity(url, request, byte[].class);

            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                throw new IOException("IPFS /cat failed, status=" + response.getStatusCode());
            }

            return response.getBody();
        } catch (Exception e) {
            throw new IOException("Failed to fetch file with CID " + cid, e);
        }
    }

    /**
     * Unpin file from IPFS (self-destruct cleanup)
     */
    public void unpinFile(String cid) {
        String url = ipfsApiUrl + "/pin/rm?arg=" + cid;

        try {
            restTemplate.postForEntity(url, null, String.class);
            log.info("Unpinned CID {} from IPFS", cid);
        } catch (Exception e) {
            log.error("Failed to unpin CID {} from IPFS", cid, e);
        }
    }

    /**
     * Trigger garbage collection (fully removes unpinned blocks)
     */
    public void garbageCollect() {
        String url = ipfsApiUrl + "/repo/gc";
        try {
            restTemplate.postForEntity(url, null, String.class);
            log.info("Triggered IPFS repo Garbage Collection (GC)");
        } catch (Exception e) {
            log.error("Failed to run IPFS repo GC", e);
        }
    }


}
