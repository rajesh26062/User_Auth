package com.rajesh.userauth.exception;
import com.rajesh.userauth.service.RegistrationService.DuplicateEmailException;
import com.rajesh.userauth.service.AuthService.InvalidCredentialsException;
import com.rajesh.userauth.service.JwtService.InvalidTokenException;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
@RestControllerAdvice
public class ApiExceptionHandler {
  @ExceptionHandler(MethodArgumentNotValidException.class)
  ResponseEntity<Map<String,String>> validation(MethodArgumentNotValidException error){
    String message=error.getBindingResult().getFieldErrors().stream()
      .map(field->field.getField()+": "+field.getDefaultMessage()).distinct().collect(Collectors.joining("; "));
    return ResponseEntity.badRequest().body(Map.of("error",message));
  }
  @ExceptionHandler(IllegalArgumentException.class)
  ResponseEntity<Map<String,String>> invalid(IllegalArgumentException error){return ResponseEntity.badRequest().body(Map.of("error",error.getMessage()));}
  @ExceptionHandler(DuplicateEmailException.class)
  ResponseEntity<Map<String,String>> duplicate(){return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error","An account with this email already exists"));}
  @ExceptionHandler(InvalidCredentialsException.class)
  ResponseEntity<Map<String,String>> badCredentials(){return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error","Invalid email or password"));}
  @ExceptionHandler(InvalidTokenException.class)
  ResponseEntity<Map<String,String>> invalidToken(){return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error","Authentication is required"));}
}
