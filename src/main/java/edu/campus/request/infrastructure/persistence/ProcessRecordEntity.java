package edu.campus.request.infrastructure.persistence;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "process_record")
public class ProcessRecordEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 40)
    private String action;

    @Column(nullable = false, length = 200)
    private String comment;

    @Column(nullable = false)
    private LocalDateTime processedAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "service_request_id")
    private ServiceRequestEntity serviceRequest;

    protected ProcessRecordEntity() {
    }

    public ProcessRecordEntity(String action, String comment, LocalDateTime processedAt) {
        this.action = action;
        this.comment = comment;
        this.processedAt = processedAt;
    }

    public String getAction() {
        return action;
    }

    public String getComment() {
        return comment;
    }

    public LocalDateTime getProcessedAt() {
        return processedAt;
    }

    public ServiceRequestEntity getServiceRequest() {
        return serviceRequest;
    }

    public void setServiceRequest(ServiceRequestEntity serviceRequest) {
        this.serviceRequest = serviceRequest;
    }
}
