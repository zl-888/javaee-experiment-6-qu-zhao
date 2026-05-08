package edu.campus.request.infrastructure.persistence;

import edu.campus.request.application.ServiceRequestService;
import edu.campus.request.domain.ApplicationStatus;
import edu.campus.request.interfaces.rest.dto.request.AddProcessRecordRequest;
import edu.campus.request.interfaces.rest.dto.request.CreateServiceRequestRequest;
import edu.campus.shared.application.exception.BusinessConflictException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
class ServiceRequestTransactionIntegrationTest {

    @Autowired
    private ServiceRequestService serviceRequestService;

    @Autowired
    private ServiceRequestRepository serviceRequestRepository;

    @Test
    void shouldRollbackWhenFailureOccursAfterStateChange() {
        CreateServiceRequestRequest createRequest = new CreateServiceRequestRequest();
        createRequest.setItemType("NetworkRepair");
        createRequest.setContent("宿舍网络掉线，需要检修。\n");
        createRequest.setAttachments(List.of("network-photo.jpg"));
        Long id = serviceRequestService.create(createRequest).getId();

        AddProcessRecordRequest approveRequest = new AddProcessRecordRequest();
        approveRequest.setAction("APPROVE");
        approveRequest.setComment("先模拟审批，再触发异常");

        assertThatThrownBy(() -> serviceRequestService.simulateFailureAfterProcess(id, approveRequest))
                .isInstanceOf(BusinessConflictException.class)
                .hasMessageContaining("模拟异常");

        ServiceRequestEntity reloaded = serviceRequestRepository.findById(id).orElseThrow();
        assertThat(reloaded.getCurrentStatus()).isEqualTo(ApplicationStatus.SUBMITTED);
        assertThat(reloaded.getProcessRecords()).hasSize(1);
        assertThat(reloaded.getProcessRecords().get(0).getAction()).isEqualTo("SUBMIT");
    }
}
