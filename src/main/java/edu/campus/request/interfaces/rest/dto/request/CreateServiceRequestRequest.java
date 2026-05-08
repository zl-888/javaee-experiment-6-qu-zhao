package edu.campus.request.interfaces.rest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

public class CreateServiceRequestRequest {

    @NotBlank(message = "事项类型不能为空")
    private String itemType;

    @NotBlank(message = "申请内容不能为空")
    @Size(max = 500, message = "申请内容长度不能超过500")
    private String content;

    @Size(max = 5, message = "附件数量不能超过5个")
    private List<String> attachments = new ArrayList<>();

    public String getItemType() {
        return itemType;
    }

    public void setItemType(String itemType) {
        this.itemType = itemType;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public List<String> getAttachments() {
        return attachments;
    }

    public void setAttachments(List<String> attachments) {
        this.attachments = attachments;
    }
}
