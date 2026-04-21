package org.example.mobileassignment.repository;

import org.example.mobileassignment.entity.Follow;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FollowRepository extends JpaRepository<Follow, UUID> {

    Optional<Follow> findByFollowerIdAndFollowingId(UUID followerId, UUID followingId);

    boolean existsByFollowerIdAndFollowingId(UUID followerId, UUID followingId);

    List<Follow> findByFollowerId(UUID followerId, Pageable pageable);

    List<Follow> findByFollowingId(UUID followingId, Pageable pageable);

    int countByFollowingId(UUID userId);

    int countByFollowerId(UUID userId);

    @Query("SELECT f.followingId FROM Follow f WHERE f.followerId = :userId")
    List<UUID> findFollowingIdsByFollowerId(@Param("userId") UUID userId);

    void deleteByFollowerIdAndFollowingId(UUID followerId, UUID followingId);
}