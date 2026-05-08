package edu.campus.announcement.infrastructure.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface AnnouncementRepository extends JpaRepository<AnnouncementEntity, Long> {

    @Query("""
            select a from AnnouncementEntity a
            where (:audience is null or :audience = '' or lower(a.audience) = lower(:audience))
              and (:keyword is null or :keyword = ''
                   or lower(a.title) like lower(concat('%', :keyword, '%'))
                   or lower(a.content) like lower(concat('%', :keyword, '%')))
              and (:publishedFrom is null or a.publishedAt >= :publishedFrom)
              and (:publishedToExclusive is null or a.publishedAt < :publishedToExclusive)
            order by a.publishedAt desc
            """)
    Page<AnnouncementEntity> search(
            @Param("audience") String audience,
            @Param("keyword") String keyword,
            @Param("publishedFrom") LocalDateTime publishedFrom,
            @Param("publishedToExclusive") LocalDateTime publishedToExclusive,
            Pageable pageable
    );
}
