package edu.sst.volunteershifthub.exception;
import edu.sst.volunteershifthub.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.http.*; import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*; import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import java.util.*;
@RestControllerAdvice
public class GlobalExceptionHandler {
 private static final Logger log=LoggerFactory.getLogger(GlobalExceptionHandler.class);
 private ErrorResponse body(HttpStatus s,String m,HttpServletRequest r,Map<String,String> e){return new ErrorResponse(s.value(),m,r.getRequestURI(),e);}
 @ExceptionHandler(OrganizerProfileNotFoundException.class) public ResponseEntity<ErrorResponse> handleOrganizerProfileNotFound(OrganizerProfileNotFoundException x,HttpServletRequest r){return ResponseEntity.status(404).body(body(HttpStatus.NOT_FOUND,x.getMessage(),r,Map.of()));}
 @ExceptionHandler(VolunteerShiftNotFoundException.class) public ResponseEntity<ErrorResponse> handleVolunteerShiftNotFound(VolunteerShiftNotFoundException x,HttpServletRequest r){return ResponseEntity.status(404).body(body(HttpStatus.NOT_FOUND,x.getMessage(),r,Map.of()));}
 @ExceptionHandler(DuplicateOrganizerProfileEmailException.class) public ResponseEntity<ErrorResponse> handleDuplicateOrganizerProfileEmail(DuplicateOrganizerProfileEmailException x,HttpServletRequest r){return ResponseEntity.status(409).body(body(HttpStatus.CONFLICT,x.getMessage(),r,Map.of()));}
 @ExceptionHandler(InvalidRequestException.class) public ResponseEntity<ErrorResponse> handleInvalidRequest(InvalidRequestException x,HttpServletRequest r){return ResponseEntity.badRequest().body(body(HttpStatus.BAD_REQUEST,x.getMessage(),r,Map.of()));}
 @ExceptionHandler(MethodArgumentNotValidException.class) public ResponseEntity<ErrorResponse> handleBodyValidation(MethodArgumentNotValidException x,HttpServletRequest r){Map<String,String> e=new TreeMap<>();x.getBindingResult().getFieldErrors().forEach(v->e.put(v.getField(),v.getDefaultMessage()));return ResponseEntity.badRequest().body(body(HttpStatus.BAD_REQUEST,"Validation failed",r,e));}
 @ExceptionHandler({ConstraintViolationException.class,HandlerMethodValidationException.class}) public ResponseEntity<ErrorResponse> handleParameterValidation(Exception x,HttpServletRequest r){Map<String,String> e=new TreeMap<>();if(x instanceof ConstraintViolationException c)c.getConstraintViolations().forEach(v->e.put(v.getPropertyPath().toString(),v.getMessage()));return ResponseEntity.badRequest().body(body(HttpStatus.BAD_REQUEST,"Validation failed",r,e));}
 @ExceptionHandler({HttpMessageNotReadableException.class,MethodArgumentTypeMismatchException.class,MissingServletRequestParameterException.class}) public ResponseEntity<ErrorResponse> handleMalformedRequest(Exception x,HttpServletRequest r){return ResponseEntity.badRequest().body(body(HttpStatus.BAD_REQUEST,"Malformed or incomplete request",r,Map.of()));}
 @ExceptionHandler(HttpRequestMethodNotSupportedException.class) public ResponseEntity<ErrorResponse> method(HttpRequestMethodNotSupportedException x,HttpServletRequest r){return ResponseEntity.status(405).body(body(HttpStatus.METHOD_NOT_ALLOWED,"Method not allowed",r,Map.of()));}
 @ExceptionHandler(HttpMediaTypeNotSupportedException.class) public ResponseEntity<ErrorResponse> media(HttpMediaTypeNotSupportedException x,HttpServletRequest r){return ResponseEntity.status(415).body(body(HttpStatus.UNSUPPORTED_MEDIA_TYPE,"Unsupported media type",r,Map.of()));}
 @ExceptionHandler(Exception.class) public ResponseEntity<ErrorResponse> catchAll(Exception x,HttpServletRequest r){log.error("Unhandled request failure at {}",r.getRequestURI(),x);return ResponseEntity.internalServerError().body(body(HttpStatus.INTERNAL_SERVER_ERROR,"Internal server error",r,Map.of()));}
}
