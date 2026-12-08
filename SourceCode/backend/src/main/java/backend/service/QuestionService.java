package backend.service;

import backend.dto.QuestionRequestDTO;
import backend.dto.ReplyRequestDTO;
import backend.entity.Product;
import backend.entity.ProductQuestion;
import backend.entity.User;
import backend.exception.ResourceNotFoundException;
import backend.repository.ProductQuestionRepository;
import backend.repository.ProductRepository;
import backend.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class QuestionService {

    private final ProductQuestionRepository questionRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public QuestionService(ProductQuestionRepository questionRepository,
                           ProductRepository productRepository,
                           UserRepository userRepository) {
        this.questionRepository = questionRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    public ProductQuestion askQuestion(Long userId, QuestionRequestDTO dto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Kullanici bulunamadi: " + userId));

        Product product = productRepository.findById(dto.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Urun bulunamadi: " + dto.getProductId()));

        ProductQuestion question = new ProductQuestion();
        question.setUser(user);
        question.setProduct(product);
        question.setQuestionText(dto.getQuestionText());
        question.setCreatedAt(LocalDateTime.now());

        return questionRepository.save(question);
    }

    public List<ProductQuestion> getQuestionsByProduct(Long productId) {
        return questionRepository.findByProductIdOrderByCreatedAtDesc(productId);
    }

    public ProductQuestion answerQuestion(Long questionId, ReplyRequestDTO dto) {
        ProductQuestion question = questionRepository.findById(questionId)
                .orElseThrow(() -> new ResourceNotFoundException("Soru bulunamadi: " + questionId));

        question.setAnswerText(dto.getReplyText());
        return questionRepository.save(question);
    }
}