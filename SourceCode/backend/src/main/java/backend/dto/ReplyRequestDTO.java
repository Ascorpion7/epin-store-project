package backend.dto;

import jakarta.validation.constraints.NotBlank;

public class ReplyRequestDTO {

    @NotBlank(message = "Yanit metni bos olamaz")
    private String replyText;

    public String getReplyText() {
        return replyText;
    }

    public void setReplyText(String replyText) {
        this.replyText = replyText;
    }
}