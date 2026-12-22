package com.group2.blogplatform.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.group2.blogplatform.dto.request.CreateReportRequest;
import com.group2.blogplatform.dto.response.CreateReportResponse;
import com.group2.blogplatform.entity.Report;
import com.group2.blogplatform.entity.StatusPost;
import com.group2.blogplatform.entity.StatusReport;
import com.group2.blogplatform.repository.CommentRepository;
import com.group2.blogplatform.repository.PostRepository;
import com.group2.blogplatform.repository.ReportRepository;
import com.group2.blogplatform.repository.UserRepository;
import com.group2.blogplatform.service.implementation.ReportServiceImpl;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReportServiceImplTest {
    @Mock
    ReportRepository reports;
    @Mock
    PostRepository posts;
    @Mock
    CommentRepository comments;
    @Mock
    UserRepository users;
    @InjectMocks
    ReportServiceImpl service;

    @Test
    void reportingPostCreatesPendingReportWithReasonAndNote() {
        when(users.findByID(5L)).thenReturn(TestEntities.user(5L));
        when(posts.findById(1L)).thenReturn(Optional.of(TestEntities.post(1L, StatusPost.PUBLISHED)));

        CreateReportResponse response = service.createReport(request(1L, null, " Spam ", " ads "), 5L);

        assertThat(response.isSuccess()).isTrue();
        ArgumentCaptor<Report> saved = ArgumentCaptor.forClass(Report.class);
        verify(reports).save(saved.capture());
        assertThat(saved.getValue().getReason()).isEqualTo("Spam - ads");
        assertThat(saved.getValue().getStatusReport()).isEqualTo(StatusReport.PENDING);
        assertThat(saved.getValue().getPost().getId()).isEqualTo(1L);
    }

    @Test
    void reportingCommentTargetsComment() {
        when(users.findByID(5L)).thenReturn(TestEntities.user(5L));
        when(comments.findById(3L)).thenReturn(Optional.of(TestEntities.comment(3L)));

        assertThat(service.createReport(request(null, 3L, "Rude", null), 5L).isSuccess()).isTrue();
    }

    @Test
    void mustTargetExactlyOnePostOrComment() {
        assertThat(service.createReport(request(1L, 3L, "Spam", null), 5L).getMessage())
                .isEqualTo("Report must target exactly one post or one comment");
        assertThat(service.createReport(request(null, null, "Spam", null), 5L).isSuccess()).isFalse();
        verify(reports, never()).save(any());
    }

    @Test
    void blankReasonIsRejected() {
        assertThat(service.createReport(request(1L, null, "   ", null), 5L).getMessage())
                .isEqualTo("Please provide a reason for the report");
    }

    @Test
    void sameUserCannotReportSamePostTwice() {
        when(users.findByID(5L)).thenReturn(TestEntities.user(5L));
        when(posts.findById(1L)).thenReturn(Optional.of(TestEntities.post(1L, StatusPost.PUBLISHED)));
        when(reports.existsByReporter_IdAndPost_Id(5L, 1L)).thenReturn(true);

        assertThat(service.createReport(request(1L, null, "Spam", null), 5L).getMessage())
                .isEqualTo("You have already reported this post");
        verify(reports, never()).save(any());
    }

    @Test
    void missingPostIsRejected() {
        when(users.findByID(5L)).thenReturn(TestEntities.user(5L));
        when(posts.findById(1L)).thenReturn(Optional.empty());

        assertThat(service.createReport(request(1L, null, "Spam", null), 5L).getMessage()).isEqualTo("Post not found");
    }

    private static CreateReportRequest request(Long postId, Long commentId, String reason, String note) {
        return new CreateReportRequest(postId, commentId, reason, note);
    }
}
