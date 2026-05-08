package edu.campus.request.application;

import edu.campus.request.domain.ApplicationStatus;
import edu.campus.request.domain.ProcessRecord;
import edu.campus.request.infrastructure.persistence.ServiceRequestEntity;
import edu.campus.request.infrastructure.persistence.ServiceRequestRepository;
import edu.campus.request.interfaces.rest.dto.request.AddProcessRecordRequest;
import edu.campus.request.interfaces.rest.dto.request.CreateServiceRequestRequest;
import edu.campus.shared.application.exception.BusinessConflictException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServiceRequestServiceTest {

    @Mock
    private ServiceRequestRepository serviceRequestRepository;

    @InjectMocks
    private ServiceRequestService serviceRequestService;

    @Test
    void shouldCreateRequestWithSubmitRecord() {
        CreateServiceRequestRequest request = new CreateServiceRequestRequest();
        request.setItemType("DormitoryRepair");
        request.setContent("宿舍空调损坏，需要报修。");
        request.setAttachments(List.of("photo-1.jpg"));

        when(serviceRequestRepository.save(any(ServiceRequestEntity.class))).thenAnswer(invocation -> {
            ServiceRequestEntity entity = invocation.getArgument(0);
            setId(entity, 2001L);
            return entity;
        });

        var created = serviceRequestService.create(request);

        assertThat(created.getId()).isEqualTo(2001L);
        assertThat(created.getCurrentStatus()).isEqualTo(ApplicationStatus.SUBMITTED);
        assertThat(created.getProcessRecords()).hasSize(1);
        assertThat(created.getProcessRecords().get(0).action()).isEqualTo("SUBMIT");
        verify(serviceRequestRepository).save(any(ServiceRequestEntity.class));
    }

    @Test
    void shouldApproveRequestAndAppendProcessRecord() {
        ServiceRequestEntity entity = new ServiceRequestEntity(
                "DormitoryRepair",
                "门锁损坏",
                List.of("door.jpg"),
                ApplicationStatus.SUBMITTED
        );
        setId(entity, 999L);
        when(serviceRequestRepository.findById(999L)).thenReturn(Optional.of(entity));
        when(serviceRequestRepository.save(any(ServiceRequestEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AddProcessRecordRequest request = processRequest("APPROVE", "信息完整，同意处理");

        ProcessRecord record = serviceRequestService.addProcessRecord(999L, request);

        assertThat(record.action()).isEqualTo("APPROVE");
        assertThat(entity.getCurrentStatus()).isEqualTo(ApplicationStatus.APPROVED);
        assertThat(entity.getProcessRecords()).hasSize(1);

        ArgumentCaptor<ServiceRequestEntity> captor = ArgumentCaptor.forClass(ServiceRequestEntity.class);
        verify(serviceRequestRepository).save(captor.capture());
        assertThat(captor.getValue().getCurrentStatus()).isEqualTo(ApplicationStatus.APPROVED);
    }

    @Test
    void shouldReturnThenResubmitRequestAndAppendProcessRecords() {
        ServiceRequestEntity entity = new ServiceRequestEntity(
                "DormitoryRepair",
                "门锁损坏",
                List.of("door.jpg"),
                ApplicationStatus.SUBMITTED
        );
        setId(entity, 1001L);
        when(serviceRequestRepository.findById(1001L)).thenReturn(Optional.of(entity));
        when(serviceRequestRepository.save(any(ServiceRequestEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ProcessRecord returnRecord = serviceRequestService.addProcessRecord(
                1001L,
                processRequest("RETURN", "材料照片不清晰，请补充上传")
        );
        assertThat(returnRecord.action()).isEqualTo("RETURN");
        assertThat(entity.getCurrentStatus()).isEqualTo(ApplicationStatus.RETURNED);

        ProcessRecord resubmitRecord = serviceRequestService.addProcessRecord(
                1001L,
                processRequest("RESUBMIT", "已补充新的材料照片")
        );
        assertThat(resubmitRecord.action()).isEqualTo("RESUBMIT");
        assertThat(entity.getCurrentStatus()).isEqualTo(ApplicationStatus.SUBMITTED);
        assertThat(entity.getProcessRecords())
                .extracting("action")
                .containsExactly("RETURN", "RESUBMIT");

        verify(serviceRequestRepository, times(2)).save(any(ServiceRequestEntity.class));
    }

    @Test
    void shouldRejectApproveFromReturnedStatus() {
        ServiceRequestEntity entity = new ServiceRequestEntity(
                "DormitoryRepair",
                "门锁损坏",
                List.of(),
                ApplicationStatus.RETURNED
        );
        setId(entity, 1002L);
        when(serviceRequestRepository.findById(1002L)).thenReturn(Optional.of(entity));

        assertThatThrownBy(() -> serviceRequestService.addProcessRecord(
                1002L,
                processRequest("APPROVE", "试图绕过重新提交")
        ))
                .isInstanceOf(BusinessConflictException.class)
                .hasMessageContaining("APPROVE");

        verify(serviceRequestRepository, never()).save(any());
    }

    @Test
    void shouldRejectInvalidTransition() {
        ServiceRequestEntity entity = new ServiceRequestEntity(
                "DormitoryRepair",
                "门锁损坏",
                List.of(),
                ApplicationStatus.COMPLETED
        );
        setId(entity, 1000L);
        when(serviceRequestRepository.findById(1000L)).thenReturn(Optional.of(entity));

        assertThatThrownBy(() -> serviceRequestService.addProcessRecord(
                1000L,
                processRequest("APPROVE", "重复审批")
        ))
                .isInstanceOf(BusinessConflictException.class)
                .hasMessageContaining("APPROVE");

        verify(serviceRequestRepository, never()).save(any());
    }

    private AddProcessRecordRequest processRequest(String action, String comment) {
        AddProcessRecordRequest request = new AddProcessRecordRequest();
        request.setAction(action);
        request.setComment(comment);
        return request;
    }

    private void setId(ServiceRequestEntity entity, Long id) {
        try {
            var idField = ServiceRequestEntity.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(entity, id);
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }
}
