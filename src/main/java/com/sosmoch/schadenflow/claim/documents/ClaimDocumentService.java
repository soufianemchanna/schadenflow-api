package com.sosmoch.schadenflow.claim.documents;


import com.sosmoch.schadenflow.claim.domain.Claim;
import com.sosmoch.schadenflow.claim.exceptions.InvalidClaimRequestException;
import com.sosmoch.schadenflow.infrastructure.storage.StorageProperties;
import com.sosmoch.schadenflow.infrastructure.storage.StorageService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class ClaimDocumentService {
    static final int MAX_FILES = 10;
    static final long MAX_SIZE_BYTES = 10L * 1024 * 1024;
    static final Set<String> ALLOWED_MIME = Set.of("application/pdf", "image/jpeg", "image/png");
    static final Duration UPLOAD_URL_TTL = Duration.ofMinutes(15);
    static final Duration DOWNLOAD_URL_TTL = Duration.ofMinutes(10);

    private final StorageService storage;
    private final ClaimDocumentRepository documents;
    private final StorageProperties props;

    ClaimDocumentService(StorageService storage, ClaimDocumentRepository documents, StorageProperties props) {
        this.storage = storage;
        this.documents = documents;
        this.props = props;
    }

    public List<UploadTarget> prepareUploads(UUID claimId, List<UploadRequest> files) {
        if (files == null || files.isEmpty()) {
            throw new InvalidClaimRequestException("At least one file is required");
        }
        if (documents.countByClaimId(claimId) + files.size() > MAX_FILES) {
            throw new InvalidClaimRequestException("A claim can have at most " + MAX_FILES + " documents");
        }
        return files.stream().map(f -> {
            validate(f.fileName(), f.mimeType(), f.sizeBytes());
            String key = "claims/%s/%s-%s".formatted(claimId, UUID.randomUUID(), sanitize(f.fileName()));
            return new UploadTarget(f.fileName(), key, storage.generateUploadUrl(key, f.mimeType()).toString());
        }).toList();
    }

    public void verify(UUID claimId, List<DocumentRef> refs) {
        if (refs.isEmpty()) return;
        if (documents.countByClaimId(claimId) + refs.size() > MAX_FILES) {
            throw new InvalidClaimRequestException("A claim can have at most " + MAX_FILES + " documents");
        }
        String prefix = "claims/" + claimId + "/";
        Set<String> seen = new HashSet<>();
        for (DocumentRef ref : refs) {
            validate(ref.fileName(), ref.mimeType(), ref.sizeBytes());
            String key = ref.objectKey();
            if (key == null || !key.startsWith(prefix) || key.contains("..")
                    || !seen.add(key) || documents.existsByObjectKey(key)) {
                throw new InvalidClaimRequestException("Invalid document reference: " + ref.fileName());
            }
            if (!storage.exists(key)) {
                throw new InvalidClaimRequestException("File was not uploaded: " + ref.fileName());
            }
        }
    }

    public void persist(Claim claim, List<DocumentRef> refs) {
        for (DocumentRef ref : refs) {
            documents.save(ClaimDocument.builder()
                    .claim(claim)
                    .fileName(ref.fileName())
                    .storedFileName(ref.objectKey().substring(ref.objectKey().lastIndexOf('/') + 1))
                    .bucketName(props.getBucketName())
                    .mimeType(ref.mimeType())
                    .fileSizeBytes(ref.sizeBytes())
                    .objectKey(ref.objectKey())
                    .build());
        }
    }

    public long count(UUID claimId) {
        return documents.countByClaimId(claimId);
    }

    @Transactional(readOnly = true)
    public List<ClaimDocumentView> listWithDownloadUrls(UUID claimId) {
        return documents.findByClaimIdOrderByUploadedAtAsc(claimId).stream()
                .map(d -> new ClaimDocumentView(d.getId(), d.getFileName(), d.getMimeType(), d.getFileSizeBytes(),
                        d.getUploadedAt(), storage.generateDownloadUrl(d.getObjectKey()).toString()))
                .toList();
    }

    private static void validate(String fileName, String mimeType, long sizeBytes) {
        if (fileName == null || fileName.isBlank()) {
            throw new InvalidClaimRequestException("File name is required");
        }
        if (mimeType == null || !ALLOWED_MIME.contains(mimeType)) {
            throw new InvalidClaimRequestException("Unsupported file type: " + mimeType);
        }
        if (sizeBytes <= 0 || sizeBytes > MAX_SIZE_BYTES) {
            throw new InvalidClaimRequestException("File size must be between 1 byte and 10 MB: " + fileName);
        }
    }

    private static String sanitize(String name) {
        String s = name.replaceAll("[^A-Za-z0-9._-]", "_");
        return s.length() > 100 ? s.substring(s.length() - 100) : s;
    }
}
