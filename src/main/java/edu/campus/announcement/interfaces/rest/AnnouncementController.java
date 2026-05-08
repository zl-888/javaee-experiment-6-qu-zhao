package edu.campus.announcement.interfaces.rest;

import edu.campus.announcement.application.AnnouncementService;
import edu.campus.announcement.domain.Announcement;
import edu.campus.announcement.interfaces.rest.dto.request.AnnouncementQueryRequest;
import edu.campus.announcement.interfaces.rest.vo.AnnouncementDetailVO;
import edu.campus.announcement.interfaces.rest.vo.AnnouncementPageVO;
import edu.campus.announcement.interfaces.rest.vo.AnnouncementSummaryVO;
import edu.campus.shared.application.response.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/announcements")
@Validated
public class AnnouncementController {

    private final AnnouncementService announcementService;

    public AnnouncementController(AnnouncementService announcementService) {
        this.announcementService = announcementService;
    }

    @GetMapping
    public ApiResponse<AnnouncementPageVO> listAnnouncements(@Valid AnnouncementQueryRequest request) {
        Page<Announcement> result = announcementService.listAnnouncements(
                request.getAudience(),
                request.getKeyword(),
                request.getPublishedFrom(),
                request.getPublishedTo(),
                request.getPage(),
                request.getSize()
        );
        List<AnnouncementSummaryVO> items = result.getContent().stream()
                .map(this::toSummaryVO)
                .toList();
        return ApiResponse.success(new AnnouncementPageVO(
                items,
                request.getPage(),
                request.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        ));
    }

    @GetMapping("/{id}")
    public ApiResponse<AnnouncementDetailVO> getAnnouncement(@PathVariable Long id) {
        return ApiResponse.success(toDetailVO(announcementService.getAnnouncement(id)));
    }

    private AnnouncementSummaryVO toSummaryVO(Announcement announcement) {
        return new AnnouncementSummaryVO(
                announcement.id(),
                announcement.title(),
                announcement.audience(),
                announcement.publishedAt().toString()
        );
    }

    private AnnouncementDetailVO toDetailVO(Announcement announcement) {
        return new AnnouncementDetailVO(
                announcement.id(),
                announcement.title(),
                announcement.content(),
                announcement.audience(),
                announcement.publishedAt().toString()
        );
    }
}
