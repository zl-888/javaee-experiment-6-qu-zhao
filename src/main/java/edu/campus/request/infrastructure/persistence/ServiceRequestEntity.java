package edu.campus.request.infrastructure.persistence;

import edu.campus.request.domain.ApplicationStatus;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "service_request")
public class ServiceRequestEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60)
    private String itemType;

    @Column(nullable = false, length = 500)
    private String content;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "service_request_attachment", joinColumns = @JoinColumn(name = "service_request_id"))
    @Column(name = "attachment_name", nullable = false, length = 255)
    private List<String> attachments = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ApplicationStatus currentStatus;

    @OneToMany(mappedBy = "serviceRequest", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("processedAt asc")
    private List<ProcessRecordEntity> processRecords = new ArrayList<>();

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    protected ServiceRequestEntity() {
    }

    public ServiceRequestEntity(String itemType, String content, List<String> attachments, ApplicationStatus currentStatus) {
        this.itemType = itemType;
        this.content = content;
        this.attachments = attachments == null ? new ArrayList<>() : new ArrayList<>(attachments);
        this.currentStatus = currentStatus;
    }

    @PrePersist
    public void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public void addProcessRecord(ProcessRecordEntity processRecord) {
        processRecord.setServiceRequest(this);
        this.processRecords.add(processRecord);
    }

    public Long getId() {
        return id;
    }

    public String getItemType() {
        return itemType;
    }

    public String getContent() {
        return content;
    }

    public List<String> getAttachments() {
        return attachments;
    }

    public ApplicationStatus getCurrentStatus() {
        return currentStatus;
    }

    public void setCurrentStatus(ApplicationStatus currentStatus) {
        this.currentStatus = currentStatus;
    }

    public List<ProcessRecordEntity> getProcessRecords() {
        return processRecords;
    }
}
