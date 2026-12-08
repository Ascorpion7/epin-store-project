package backend.dto;

import jakarta.validation.constraints.NotBlank;

public class SupportMessageRequestDTO {

    @NotBlank(message = "Konu basligi bos olamaz")
    private String subject;

    @NotBlank(message = "Mesaj icerigi bos olamaz")
    private String messageText;

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getMessageText() {
        return messageText;
    }

    public void setMessageText(String messageText) {
        this.messageText = messageText;
    }
}