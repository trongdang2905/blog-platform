package com.group2.blogplatform.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.group2.blogplatform.dto.response.ToggleLikeResponse;
import com.group2.blogplatform.entity.PostLike;
import com.group2.blogplatform.entity.StatusPost;
import com.group2.blogplatform.repository.PostLikeRepository;
import com.group2.blogplatform.repository.PostRepository;
import com.group2.blogplatform.repository.UserRepository;
import com.group2.blogplatform.service.implementation.LikeServiceImpl;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

@ExtendWith(MockitoExtension.class)
class LikeServiceImplTest {
    @Mock
    PostLikeRepository likes;
    @Mock
    PostRepository posts;
    @Mock
    UserRepository users;
    @InjectMocks
    LikeServiceImpl service;

    @Test
    void likingPublishedPostSavesLikeAndReturnsNewCount() {
        when(posts.findById(1L)).thenReturn(Optional.of(TestEntities.post(1L, StatusPost.PUBLISHED)));
        when(likes.existsByPost_IdAndUser_Id(1L, 5L)).thenReturn(false);
        when(users.findByID(5L)).thenReturn(TestEntities.user(5L));
        when(likes.countByPost_Id(1L)).thenReturn(3L);

        ToggleLikeResponse response = service.like(1L, 5L);

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.isLiked()).isTrue();
        assertThat(response.getLikeCount()).isEqualTo(3);
        verify(likes).save(any(PostLike.class));
    }

    @Test
    void likingTwiceDoesNotCreateSecondLike() {
        when(posts.findById(1L)).thenReturn(Optional.of(TestEntities.post(1L, StatusPost.PUBLISHED)));
        when(likes.existsByPost_IdAndUser_Id(1L, 5L)).thenReturn(true);

        assertThat(service.like(1L, 5L).isLiked()).isTrue();
        verify(likes, never()).save(any());
    }

    @Test
    void concurrentDuplicateLikeIsIgnored() {
        when(posts.findById(1L)).thenReturn(Optional.of(TestEntities.post(1L, StatusPost.PUBLISHED)));
        when(likes.existsByPost_IdAndUser_Id(1L, 5L)).thenReturn(false);
        when(users.findByID(5L)).thenReturn(TestEntities.user(5L));
        when(likes.save(any())).thenThrow(new DataIntegrityViolationException("duplicate"));
        when(likes.countByPost_Id(1L)).thenReturn(1L);

        ToggleLikeResponse response = service.like(1L, 5L);

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getLikeCount()).isEqualTo(1);
    }

    @Test
    void hiddenPostCannotBeLiked() {
        when(posts.findById(1L)).thenReturn(Optional.of(TestEntities.post(1L, StatusPost.HIDDEN)));

        ToggleLikeResponse response = service.like(1L, 5L);

        assertThat(response.isSuccess()).isFalse();
        assertThat(response.getMessage()).isEqualTo("This post is no longer available");
        verify(likes, never()).save(any());
    }

    @Test
    void missingPostReturnsNotFound() {
        when(posts.findById(9L)).thenReturn(Optional.empty());

        assertThat(service.like(9L, 5L).getMessage()).isEqualTo("Post not found");
        assertThat(service.unlike(9L, 5L).getMessage()).isEqualTo("Post not found");
    }

    @Test
    void unlikeRemovesLike() {
        when(posts.findById(1L)).thenReturn(Optional.of(TestEntities.post(1L, StatusPost.PUBLISHED)));
        when(likes.countByPost_Id(1L)).thenReturn(0L);

        ToggleLikeResponse response = service.unlike(1L, 5L);

        assertThat(response.isLiked()).isFalse();
        assertThat(response.getLikeCount()).isZero();
        verify(likes).deleteByPost_IdAndUser_Id(1L, 5L);
    }

    @Test
    void anonymousUserHasNotLiked() {
        assertThat(service.isLikedByCurrentUser(1L, null)).isFalse();
    }
}
