package edu.campus.announcement.infrastructure.persistence;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class AnnouncementRepositoryTest {

    @Autowired
    private AnnouncementRepository announcementRepository;

    @Test
    void shouldSearchByAudienceAndKeywordWithPagination() {
        saveSampleAnnouncements();

        Page<AnnouncementEntity> page = announcementRepository.search(
                "student",
                "宿舍",
                null,
                null,
                PageRequest.of(0, 1)
        );

        assertThat(page.getTotalElements()).isGreaterThanOrEqualTo(2);
        assertThat(page.getTotalPages()).isGreaterThanOrEqualTo(2);
        assertThat(page.getContent()).hasSize(1);
        assertThat(page.getContent().get(0).getTitle()).contains("宿舍");
        assertThat(page.getContent().get(0).getAudience()).isEqualTo("student");
    }

    @Test
    void shouldSearchByPublishedDateRange() {
        saveSampleAnnouncements();

        Page<AnnouncementEntity> page = announcementRepository.search(
                "student",
                "宿舍",
                LocalDateTime.of(2026, 10, 6, 0, 0),
                LocalDateTime.of(2026, 10, 7, 0, 0),
                PageRequest.of(0, 10)
        );

        assertThat(page.getTotalElements()).isEqualTo(1);
        assertThat(page.getContent().get(0).getTitle()).isEqualTo("宿舍门禁调整");
    }

    private void saveSampleAnnouncements() {
        announcementRepository.deleteAll();
        announcementRepository.save(new AnnouncementEntity(
                "宿舍停水通知",
                "3号楼停水，请提前储水。",
                "student",
                LocalDateTime.of(2026, 10, 4, 9, 30)
        ));
        announcementRepository.save(new AnnouncementEntity(
                "实验室开放安排",
                "本周实验室面向教师开放。",
                "teacher",
                LocalDateTime.of(2026, 10, 5, 10, 0)
        ));
        announcementRepository.save(new AnnouncementEntity(
                "宿舍门禁调整",
                "学生宿舍门禁时间临时调整。",
                "student",
                LocalDateTime.of(2026, 10, 6, 8, 0)
        ));
    }
}
