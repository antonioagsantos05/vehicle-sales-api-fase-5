package br.com.fiap.vehicles.api;
import br.com.fiap.vehicles.api.dto.ApiError;
import br.com.fiap.vehicles.service.BusinessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.*;
@RestControllerAdvice public class ApiExceptionHandler {
 @ExceptionHandler(BusinessException.class) ResponseEntity<ApiError> business(BusinessException e){return response(e.status(),e.getMessage(),Map.of());}
 @ExceptionHandler(DataIntegrityViolationException.class) ResponseEntity<ApiError> integrity(){return response(HttpStatus.CONFLICT,"Operação conflitante ou registro duplicado.",Map.of());}
 @ExceptionHandler(MethodArgumentNotValidException.class) ResponseEntity<ApiError> validation(MethodArgumentNotValidException e){Map<String,String> fields=new LinkedHashMap<>();e.getBindingResult().getFieldErrors().forEach(x->fields.putIfAbsent(x.getField(),x.getDefaultMessage()));return response(HttpStatus.UNPROCESSABLE_ENTITY,"Dados inválidos.",fields);}
 private ResponseEntity<ApiError> response(HttpStatus s,String message,Map<String,String> fields){return ResponseEntity.status(s).body(new ApiError(Instant.now(),s.value(),s.getReasonPhrase(),message,fields));}
}
