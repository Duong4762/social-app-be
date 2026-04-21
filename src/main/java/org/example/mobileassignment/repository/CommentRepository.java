package org.example.mobileassignment.repository;

import org.example.mobileassignment.entity.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CommentRepository extends JpaRepository<Comment, UUID> {

    Page<Comment> findByPostIdAndParentIdIsNull(UUID postId, Pageable pageable);

    Page<Comment> findByParentId(UUID parentId, Pageable pageable);

    int countByPostId(UUID postId);

    void deleteByPostId(UUID postId);
}