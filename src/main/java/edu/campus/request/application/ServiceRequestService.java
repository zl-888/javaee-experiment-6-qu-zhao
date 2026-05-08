package edu.campus.request.application;

import edu.campus.request.domain.ApplicationStatus;
import edu.campus.request.domain.ProcessRecord;
import edu.campus.request.domain.ServiceRequest;
import edu.campus.request.infrastructure.persistence.ProcessRecordEntity;
import edu.campus.request.infrastructure.persistence.ServiceRequestEntity;
import edu.campus.request.infrastructure.persistence.ServiceRequestRepository;
import edu.campus.request.interfaces.rest.dto.request.AddProcessRecordRequest;
import edu.campus.request.interfaces.rest.dto.request.CreateServiceRequestRequest;
import edu.campus.shared.application.exception.BusinessConflictException;
import edu.campus.shared.application.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class ServiceRequestService {

    private final ServiceRequestRepository serviceRequestRepository;

    public ServiceRequestService(ServiceRequestRepository serviceRequestRepository) {
        this.serviceRequestRepository = serviceRequestRepository;
    }

    @Transactional
    public ServiceRequest create(CreateServiceRequestRequest request) {
        ServiceRequestEntity serviceRequest = new ServiceRequestEntity(
                request.getItemType(),
                request.getContent(),
                request.getAttachments(),
                ApplicationStatus.SUBMITTED
        );
        serviceRequest.addProcessRecord(new ProcessRecordEntity(
                "SUBMIT",
                "申请已提交",
                LocalDateTime.now()
        ));
        return toDomain(serviceRequestRepository.save(serviceRequest));
    }

    @Transactional(readOnly = true)
    public ServiceRequest getById(Long id) {
        return toDomain(getEntityById(id));
    }

    @Transactional
    public ProcessRecord addProcessRecord(Long id, AddProcessRecordRequest request) {
        ServiceRequestEntity serviceRequest = getEntityById(id);
        String action = request.getAction().trim().toUpperCase();
        ApplicationStatus nextStatus = determineNextStatus(serviceRequest.getCurrentStatus(), action);

        serviceRequest.setCurrentStatus(nextStatus);
        ProcessRecordEntity processRecord = new ProcessRecordEntity(action, request.getComment(), LocalDateTime.now());
        serviceRequest.addProcessRecord(processRecord);
        serviceRequestRepository.save(serviceRequest);
        return new ProcessRecord(processRecord.getAction(), processRecord.getComment(), processRecord.getProcessedAt());
    }

    @Transactional
    public void simulateFailureAfterProcess(Long id, AddProcessRecordRequest request) {
        addProcessRecord(id, request);
        throw new BusinessConflictException("用于测试事务回滚的模拟异常");
    }

    private ApplicationStatus determineNextStatus(ApplicationStatus current, String action) {
        return switch (action) {
            case "APPROVE" -> {
                if (current != ApplicationStatus.SUBMITTED) {
                    throw new BusinessConflictException("当前申请状态不允许执行该动作：APPROVE");
                }
                yield ApplicationStatus.APPROVED;
            }
            case "RETURN" -> {
                if (current != ApplicationStatus.SUBMITTED) {
                    throw new BusinessConflictException("当前申请状态不允许执行该动作：RETURN");
                }
                yield ApplicationStatus.RETURNED;
            }
            case "RESUBMIT" -> {
                if (current != ApplicationStatus.RETURNED) {
                    throw new BusinessConflictException("当前申请状态不允许执行该动作：RESUBMIT");
                }
                yield ApplicationStatus.SUBMITTED;
            }
            case "COMPLETE" -> {
                if (current != ApplicationStatus.APPROVED) {
                    throw new BusinessConflictException("当前申请状态不允许执行该动作：COMPLETE");
                }
                yield ApplicationStatus.COMPLETED;
            }
            default -> throw new BusinessConflictException("不支持的处理动作：" + action);
        };
    }

    private ServiceRequestEntity getEntityById(Long id) {
        return serviceRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("申请不存在：" + id));
    }

    private ServiceRequest toDomain(ServiceRequestEntity entity) {
        ServiceRequest domain = new ServiceRequest(
                entity.getId(),
                entity.getItemType(),
                entity.getContent(),
                entity.getAttachments(),
                entity.getCurrentStatus()
        );
        entity.getProcessRecords().forEach(item -> domain.addProcessRecord(
                new ProcessRecord(item.getAction(), item.getComment(), item.getProcessedAt())
        ));
        return domain;
    }
}
