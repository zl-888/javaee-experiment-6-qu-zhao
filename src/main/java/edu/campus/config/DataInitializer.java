package edu.campus.config;

import edu.campus.announcement.infrastructure.persistence.AnnouncementEntity;
import edu.campus.announcement.infrastructure.persistence.AnnouncementRepository;
import edu.campus.request.domain.ApplicationStatus;
import edu.campus.request.infrastructure.persistence.ProcessRecordEntity;
import edu.campus.request.infrastructure.persistence.ServiceRequestEntity;
import edu.campus.request.infrastructure.persistence.ServiceRequestRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final AnnouncementRepository announcementRepository;
    private final ServiceRequestRepository serviceRequestRepository;

    public DataInitializer(AnnouncementRepository announcementRepository,
                           ServiceRequestRepository serviceRequestRepository) {
        this.announcementRepository = announcementRepository;
        this.serviceRequestRepository = serviceRequestRepository;
    }

    @Override
    public void run(String... args) {
        initAnnouncements();
        initRequests();
    }

    private void initAnnouncements() {
        if (announcementRepository.count() > 0) {
            return;
        }
        announcementRepository.saveAll(List.of(
                new AnnouncementEntity(
                        "国庆假期值班安排",
                        "请各单位根据学校通知，做好假期值班与应急联络安排。",
                        "student",
                        LocalDateTime.of(2026, 10, 1, 8, 0)
                ),
                new AnnouncementEntity(
                        "宿舍停水通知",
                        "3号楼将于本周五上午进行管线检修，请提前做好用水准备。",
                        "student",
                        LocalDateTime.of(2026, 10, 4, 9, 30)
                ),
                new AnnouncementEntity(
                        "教师教学材料提交提醒",
                        "请任课教师在周四前完成教学材料上传。",
                        "teacher",
                        LocalDateTime.of(2026, 10, 3, 15, 0)
                )
        ));
    }

    private void initRequests() {
        if (serviceRequestRepository.count() > 0) {
            return;
        }
        ServiceRequestEntity request = new ServiceRequestEntity(
                "DormitoryRepair",
                "宿舍门锁损坏，需要安排维修。",
                List.of("door-lock-photo.jpg"),
                ApplicationStatus.APPROVED
        );
        request.addProcessRecord(new ProcessRecordEntity(
                "SUBMIT",
                "申请已提交",
                LocalDateTime.of(2026, 10, 2, 10, 0)
        ));
        request.addProcessRecord(new ProcessRecordEntity(
                "APPROVE",
                "申请信息完整，同意处理。",
                LocalDateTime.of(2026, 10, 2, 11, 30)
        ));
        serviceRequestRepository.save(request);
    }
}
