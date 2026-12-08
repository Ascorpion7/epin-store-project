package backend.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map handleNotFound(ResourceNotFoundException ex) {
        Map body = new HashMap();
        body.put("timestamp", LocalDateTime.now());
        body.put("error", "Not Found");
        body.put("message", ex.getMessage());
        return body;
    }

    @ExceptionHandler(BadRequestException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map handleBadRequest(BadRequestException ex) {
        Map body = new HashMap();
        body.put("timestamp", LocalDateTime.now());
        body.put("error", "Bad Request");
        body.put("message", ex.getMessage());
        return body;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map handleValidation(MethodArgumentNotValidException ex) {
        Map body = new HashMap();
        body.put("timestamp", LocalDateTime.now());
        body.put("error", "Validation Error");
        String firstError = ex.getBindingResult().getFieldErrors().isEmpty()
                ? "Gecersiz veri girisi"
                : ex.getBindingResult().getFieldErrors().get(0).getDefaultMessage();
        body.put("message", firstError);
        return body;
    }
}