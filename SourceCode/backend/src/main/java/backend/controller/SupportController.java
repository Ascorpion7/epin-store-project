package backend.controller;

import backend.dto.ReplyRequestDTO;
import backend.dto.SupportMessageRequestDTO;
import backend.entity.SupportMessage;
import backend.service.SupportService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/support")
@CrossOrigin(origins = "*")
public class SupportController {

    private final SupportService supportService;

    public SupportController(SupportService supportService) {
        this.supportService = supportService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SupportMessage sendMessage(@RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId,
                                      @Valid @RequestBody SupportMessageRequestDTO dto) {
        return supportService.sendMessage(userId, dto);
    }

    @GetMapping
    public List<SupportMessage> getAllMessages() {
        return supportService.getAllMessages();
    }

    @GetMapping("/my")
    public List<SupportMessage> getMyMessages(@RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId) {
        return supportService.getUserMessages(userId);
    }

    @PutMapping("/{messageId}/reply")
    public SupportMessage replyMessage(@PathVariable Long messageId,
                                       @Valid @RequestBody ReplyRequestDTO dto) {
        return supportService.replyMessage(messageId, dto);
    }
}