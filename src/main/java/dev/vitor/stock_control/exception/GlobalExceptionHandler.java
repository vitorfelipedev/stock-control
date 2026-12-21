package dev.vitor.stock_control.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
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
      problemDetail.setTitle("Violação de regra de negócio");
      problemDetail.setProperty("timestamp", Instant.now());
      return problemDetail;
  }

    @ExceptionHandler(BadCredentialsException.class)
    public ProblemDetail handleBadCredentialsException(BadCredentialsException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.UNAUTHORIZED,
                "E-mail ou senha inválidos"
        );

        problemDetail.setTitle("Credenciais inválidas");
        problemDetail.setProperty("timestamp", Instant.now());

        return problemDetail;
    }

    @ExceptionHandler(DisabledException.class)
    public ProblemDetail handleDisabledException(DisabledException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.FORBIDDEN,
                "Usuário inativo"
        );

        problemDetail.setTitle("Conta desativada");
        problemDetail.setProperty("timestamp", Instant.now());

        return problemDetail;
    }

    @ExceptionHandler(AuthenticationException.class)
    public ProblemDetail handleAuthenticationException(AuthenticationException ex) {

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.UNAUTHORIZED,
                "Token ausente, inválido ou expirado"
        );

        problemDetail.setTitle("Não autenticado");
        problemDetail.setProperty("timestamp", Instant.now());

        return problemDetail;
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail handleAccessDeniedException(AccessDeniedException ex) {

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.FORBIDDEN,
                "Você não tem permissão para acessar este recurso"
        );

        problemDetail.setTitle("Acesso negado");
        problemDetail.setProperty("timestamp", Instant.now());

        return problemDetail;
    }


}

