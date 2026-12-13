package backend.controller;

import backend.dto.ReplyRequestDTO;
import backend.dto.SupportMessageRequestDTO;
import backend.entity.SupportMessage;
import backend.entity.User;
import backend.service.SupportService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/support")
public class SupportController {

    private final SupportService supportService;

    public SupportController(SupportService supportService) {
        this.supportService = supportService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SupportMessage sendMessage(@AuthenticationPrincipal User currentUser,
                                      @Valid @RequestBody SupportMessageRequestDTO dto) {
        return supportService.sendMessage(currentUser.getId(), dto);
    }

    @GetMapping
    public List<SupportMessage> getAllMessages() {
        return supportService.getAllMessages();
    }

    @GetMapping("/my")
    public List<SupportMessage> getMyMessages(@AuthenticationPrincipal User currentUser) {
        return supportService.getUserMessages(currentUser.getId());
    }

    @PutMapping("/{messageId}/reply")
    public SupportMessage replyMessage(@PathVariable Long messageId,
                                       @Valid @RequestBody ReplyRequestDTO dto) {
        return supportService.replyMessage(messageId, dto);
    }
}