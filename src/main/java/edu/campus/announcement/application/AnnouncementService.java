package edu.campus.announcement.application;

import edu.campus.announcement.domain.Announcement;
import edu.campus.announcement.infrastructure.persistence.AnnouncementEntity;
import edu.campus.announcement.infrastructure.persistence.AnnouncementRepository;
import edu.campus.shared.application.exception.BusinessConflictException;
import edu.campus.shared.application.exception.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@Transactional(readOnly = true)
public class AnnouncementService {

    private final AnnouncementRepository announcementRepository;

    public AnnouncementService(AnnouncementRepository announcementRepository) {
        this.announcementRepository = announcementRepository;
    }

    public Page<Announcement> listAnnouncements(
            String audience,
            String keyword,
            LocalDate publishedFrom,
            LocalDate publishedTo,
            int page,
            int size
    ) {
        if (publishedFrom != null && publishedTo != null && publishedFrom.isAfter(publishedTo)) {
            throw new BusinessConflictException("发布时间范围不合法：publishedFrom 不能晚于 publishedTo");
        }
        Pageable pageable = PageRequest.of(Math.max(page - 1, 0), size);
        LocalDateTime from = publishedFrom == null ? null : publishedFrom.atStartOfDay();
        LocalDateTime toExclusive = publishedTo == null ? null : publishedTo.plusDays(1).atStartOfDay();
        return announcementRepository.search(audience, keyword, from, toExclusive, pageable)
                .map(this::toDomain);
    }

    public Announcement getAnnouncement(Long id) {
        AnnouncementEntity entity = announcementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("公告不存在：" + id));
        return toDomain(entity);
    }

    private Announcement toDomain(AnnouncementEntity entity) {
        return new Announcement(
                entity.getId(),
                entity.getTitle(),
                entity.getContent(),
                entity.getAudience(),
                entity.getPublishedAt()
        );
    }
}
