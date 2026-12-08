package backend.service;

import backend.dto.ReplyRequestDTO;
import backend.dto.SupportMessageRequestDTO;
import backend.entity.SupportMessage;
import backend.entity.User;
import backend.exception.ResourceNotFoundException;
import backend.repository.SupportMessageRepository;
import backend.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SupportService {

    private final SupportMessageRepository supportRepository;
    private final UserRepository userRepository;

    public SupportService(SupportMessageRepository supportRepository,
                          UserRepository userRepository) {
        this.supportRepository = supportRepository;
        this.userRepository = userRepository;
    }

    public SupportMessage sendMessage(Long userId, SupportMessageRequestDTO dto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Kullanici bulunamadi: " + userId));

        SupportMessage message = new SupportMessage();
        message.setUser(user);
        message.setSubject(dto.getSubject());
        message.setMessageText(dto.getMessageText());
        message.setCreatedAt(LocalDateTime.now());

        return supportRepository.save(message);
    }

    public List<SupportMessage> getAllMessages() {
        return supportRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<SupportMessage> getUserMessages(Long userId) {
        return supportRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public SupportMessage replyMessage(Long messageId, ReplyRequestDTO dto) {
        SupportMessage message = supportRepository.findById(messageId)
                .orElseThrow(() -> new ResourceNotFoundException("Destek mesaji bulunamadi: " + messageId));

        message.setAdminReply(dto.getReplyText());
        return supportRepository.save(message);
    }
}