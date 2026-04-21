package org.example.mobileassignment.dto.response;

import lombok.Builder;
import lombok.Data;
import java.util.UUID;

@Data
@Builder
public class PostMediaResponse {
    private UUID id;
    private String mediaUrl;
    private String mediaType;
    private int order;
}