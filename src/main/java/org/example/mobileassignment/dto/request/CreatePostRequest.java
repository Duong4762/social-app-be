package org.example.mobileassignment.dto.request;

import lombok.Builder;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

@Data
@Builder
public class CreatePostRequest {
    private String caption;
    private String visibility;
    private List<MultipartFile> media;
}