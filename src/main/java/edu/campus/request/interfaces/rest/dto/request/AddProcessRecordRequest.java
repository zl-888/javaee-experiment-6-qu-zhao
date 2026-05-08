package edu.campus.request.interfaces.rest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AddProcessRecordRequest {

    @NotBlank(message = "处理动作不能为空")
    private String action;

    @NotBlank(message = "处理意见不能为空")
    @Size(max = 200, message = "处理意见长度不能超过200")
    private String comment;

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}
