package com.group2.blogplatform.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.group2.blogplatform.entity.Post;
import com.group2.blogplatform.entity.Report;
import com.group2.blogplatform.entity.StatusPost;
import com.group2.blogplatform.entity.StatusReport;
import com.group2.blogplatform.repository.PostRepository;
import com.group2.blogplatform.repository.ReportRepository;
import com.group2.blogplatform.repository.UserRepository;
import com.group2.blogplatform.service.implementation.ModerationServiceImpl;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ModerationServiceImplTest {
    @Mock
    ReportRepository reports;
    @Mock
    PostRepository posts;
    @Mock
    UserRepository users;
    @InjectMocks
    ModerationServiceImpl service;

    @Test
    void resolvingReportHidesReportedPost() {
        Post post = TestEntities.post(1L, StatusPost.PUBLISHED);
        Report report = reportOn(post);
        when(reports.findById(10L)).thenReturn(Optional.of(report));
        when(users.findById(2L)).thenReturn(Optional.of(TestEntities.user(2L)));
        when(reports.save(report)).thenReturn(report);
        when(posts.findById(1L)).thenReturn(Optional.of(post));

        service.reviewReport(10L, 2L, StatusReport.RESOLVED);

        assertThat(report.getStatusReport()).isEqualTo(StatusReport.RESOLVED);
        assertThat(report.getModerator().getId()).isEqualTo(2L);
        assertThat(post.getStatusPost()).isEqualTo(StatusPost.HIDDEN);
    }

    @Test
    void rejectingReportKeepsPostVisible() {
        Post post = TestEntities.post(1L, StatusPost.PUBLISHED);
        Report report = reportOn(post);
        when(reports.findById(10L)).thenReturn(Optional.of(report));
        when(users.findById(2L)).thenReturn(Optional.of(TestEntities.user(2L)));
        when(reports.save(report)).thenReturn(report);

        service.reviewReport(10L, 2L, StatusReport.REJECTED);

        assertThat(post.getStatusPost()).isEqualTo(StatusPost.PUBLISHED);
        verify(posts, never()).save(any());
    }

    @Test
    void unknownReportFails() {
        when(reports.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.reviewReport(99L, 2L, StatusReport.RESOLVED))
                .hasMessageContaining("Report not found");
    }

    @Test
    void togglePinFlipsPinnedFlag() {
        Post post = TestEntities.post(1L, StatusPost.PUBLISHED);
        when(posts.findById(1L)).thenReturn(Optional.of(post));
        when(posts.save(post)).thenReturn(post);

        assertThat(service.togglePinPost(1L).isPinned()).isTrue();
        assertThat(service.togglePinPost(1L).isPinned()).isFalse();
    }

    private static Report reportOn(Post post) {
        Report report = new Report();
        report.setId(10L);
        report.setPost(post);
        report.setStatusReport(StatusReport.PENDING);
        return report;
    }
}
