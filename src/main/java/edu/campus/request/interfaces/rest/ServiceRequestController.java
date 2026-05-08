package edu.campus.request.interfaces.rest;

import edu.campus.request.application.ServiceRequestService;
import edu.campus.request.domain.ProcessRecord;
import edu.campus.request.domain.ServiceRequest;
import edu.campus.request.interfaces.rest.dto.request.AddProcessRecordRequest;
import edu.campus.request.interfaces.rest.dto.request.CreateServiceRequestRequest;
import edu.campus.request.interfaces.rest.vo.ProcessRecordVO;
import edu.campus.request.interfaces.rest.vo.ServiceRequestCreatedVO;
import edu.campus.request.interfaces.rest.vo.ServiceRequestDetailVO;
import edu.campus.shared.application.response.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/requests")
public class ServiceRequestController {

    private final ServiceRequestService serviceRequestService;

    public ServiceRequestController(ServiceRequestService serviceRequestService) {
        this.serviceRequestService = serviceRequestService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ServiceRequestCreatedVO> createRequest(
            @Valid @RequestBody CreateServiceRequestRequest request) {
        ServiceRequest serviceRequest = serviceRequestService.create(request);
        return ApiResponse.success(
                new ServiceRequestCreatedVO(
                        serviceRequest.getId(),
                        serviceRequest.getCurrentStatus().name(),
                        "申请已提交"
                )
        );
    }

    @GetMapping("/{id}")
    public ApiResponse<ServiceRequestDetailVO> getRequest(@PathVariable Long id) {
        return ApiResponse.success(toDetailVO(serviceRequestService.getById(id)));
    }

    @GetMapping("/{id}/process-records")
    public ApiResponse<List<ProcessRecordVO>> getProcessRecord(@PathVariable long id) {
        List<ProcessRecordVO> recordVOList = serviceRequestService.getById(id).getProcessRecords().stream()
                .map(this::toProcessRecordVO)
                .toList();
        return ApiResponse.success(recordVOList);
    }

    @PostMapping("/{id}/process-records")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ProcessRecordVO> addProcessRecord(
            @PathVariable Long id,
            @Valid @RequestBody AddProcessRecordRequest request) {
        ProcessRecord processRecord = serviceRequestService.addProcessRecord(id, request);
        return ApiResponse.success(toProcessRecordVO(processRecord));
    }

    private ServiceRequestDetailVO toDetailVO(ServiceRequest serviceRequest) {
        List<ProcessRecordVO> recordVOList = serviceRequest.getProcessRecords().stream()
                .map(this::toProcessRecordVO)
                .toList();

        return new ServiceRequestDetailVO(
                serviceRequest.getId(),
                serviceRequest.getItemType(),
                serviceRequest.getContent(),
                serviceRequest.getCurrentStatus().name(),
                serviceRequest.getAttachments(),
                recordVOList
        );
    }

    private ProcessRecordVO toProcessRecordVO(ProcessRecord processRecord) {
        return new ProcessRecordVO(
                processRecord.action(),
                processRecord.comment(),
                processRecord.processedAt().toString()
        );
    }
}
