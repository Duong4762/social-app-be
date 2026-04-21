package org.example.mobileassignment.repository;

import org.example.mobileassignment.entity.PostMedia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PostMediaRepository extends JpaRepository<PostMedia, UUID> {

    List<PostMedia> findByPostIdOrderByOrderAsc(UUID postId);

    void deleteByPostId(UUID postId);
}