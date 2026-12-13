package backend.controller;

import backend.dto.QuestionRequestDTO;
import backend.dto.ReplyRequestDTO;
import backend.entity.ProductQuestion;
import backend.entity.User;
import backend.service.QuestionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/questions")
public class QuestionController {

    private final QuestionService questionService;

    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductQuestion askQuestion(@AuthenticationPrincipal User currentUser,
                                       @Valid @RequestBody QuestionRequestDTO dto) {
        return questionService.askQuestion(currentUser.getId(), dto);
    }

    @GetMapping("/product/{productId}")
    public List<ProductQuestion> getProductQuestions(@PathVariable Long productId) {
        return questionService.getQuestionsByProduct(productId);
    }

    @PutMapping("/{questionId}/answer")
    public ProductQuestion answerQuestion(@PathVariable Long questionId,
                                          @Valid @RequestBody ReplyRequestDTO dto) {
        return questionService.answerQuestion(questionId, dto);
    }
}