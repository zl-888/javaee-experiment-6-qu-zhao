package edu.campus.request.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ServiceRequest {

    private final Long id;
    private final String itemType;
    private final String content;
    private final List<String> attachments;
    private ApplicationStatus currentStatus;
    private final List<ProcessRecord> processRecords;

    public ServiceRequest(Long id, String itemType, String content, List<String> attachments, ApplicationStatus currentStatus) {
        this.id = id;
        this.itemType = itemType;
        this.content = content;
        this.attachments = new ArrayList<>(attachments);
        this.currentStatus = currentStatus;
        this.processRecords = new ArrayList<>();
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
        return Collections.unmodifiableList(attachments);
    }

    public ApplicationStatus getCurrentStatus() {
        return currentStatus;
    }

    public List<ProcessRecord> getProcessRecords() {
        return Collections.unmodifiableList(processRecords);
    }

    public void addProcessRecord(ProcessRecord processRecord) {
        this.processRecords.add(processRecord);
    }

    public void updateStatus(ApplicationStatus currentStatus) {
        this.currentStatus = currentStatus;
    }
}
