package org.example.mobileassignment.dto.request;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

public class PostRequest {
    private String postId; // for update
    @NotBlank
    private String caption;
    @NotBlank
    private String visibility;
    private String location;
    @NotNull
    private List<MediaDto> media;
    private List<String> taggedUserIds;

    // getters and setters
    public String getPostId() { return postId; }
    public void setPostId(String postId) { this.postId = postId; }
    public String getCaption() { return caption; }
    public void setCaption(String caption) { this.caption = caption; }
    public String getVisibility() { return visibility; }
    public void setVisibility(String visibility) { this.visibility = visibility; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public List<MediaDto> getMedia() { return media; }
    public void setMedia(List<MediaDto> media) { this.media = media; }
    public List<String> getTaggedUserIds() { return taggedUserIds; }
    public void setTaggedUserIds(List<String> taggedUserIds) { this.taggedUserIds = taggedUserIds; }

    public static class MediaDto {
        @NotBlank
        private String mediaUrl;
        @NotBlank
        private String mediaType;
        @NotNull
        private Integer order;
        // getters and setters
        public String getMediaUrl() { return mediaUrl; }
        public void setMediaUrl(String mediaUrl) { this.mediaUrl = mediaUrl; }
        public String getMediaType() { return mediaType; }
        public void setMediaType(String mediaType) { this.mediaType = mediaType; }
        public Integer getOrder() { return order; }
        public void setOrder(Integer order) { this.order = order; }
    }
}
