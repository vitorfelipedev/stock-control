package dev.vitor.stock_control.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleResourseNotFoundException(ResourceNotFoundException ex){
      ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
              HttpStatus.NOT_FOUND,
              ex.getMessage()
      );

      problemDetail.setTitle("Recurso não encontrado");
      problemDetail.setProperty("timestamp", Instant.now());

      return problemDetail;
    };

  @ExceptionHandler(BusinessRuleException.class)
  public ProblemDetail handleBusinessRuleException(BusinessRuleException ex){
      ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
              HttpStatus.CONFLICT,
              ex.getMessage()
      );
      problemDetail.setTitle("Violação de regra de negócio");
      problemDetail.setProperty("timestamp", Instant.now());

      return problemDetail;
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public  ProblemDetail handleMethodArgumentNotValidException(MethodArgumentNotValidException ex){
    ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
            HttpStatus.BAD_REQUEST,
            "Requisição inválida"

    );
    problemDetail.setTitle("Erro de validação");
    Map<String, String> errors = ex.getBindingResult().getFieldErrors().stream().collect(Collectors.toMap(FieldError::getField, FieldError::getDefaultMessage, (existing, replacement) -> existing + "; " + replacement));
    problemDetail.setProperty("errors", errors);
    problemDetail.setProperty("timestamp", Instant.now());
    return problemDetail;
  }

  @ExceptionHandler(EmailAlreadyExistsException.class)
    public ProblemDetail handleEmailAlreadyExistsException(EmailAlreadyExistsException ex){
      ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
              HttpStatus.CONFLICT,
              ex.getMessage()
      );
      problemDetail.setDetail("Violação de regra de negócio");
      problemDetail.setProperty("timestamp", Instant.now());
      return problemDetail;
  }
}

