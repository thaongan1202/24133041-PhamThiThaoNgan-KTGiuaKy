package vn.quylop.dto;

import org.springframework.web.multipart.MultipartFile;

public record ProjectForm_24133041(String code, String name, Long categoryId, Long campaignId, String direction,
                           Long amount, String eventDate, String description, MultipartFile proof) {}
