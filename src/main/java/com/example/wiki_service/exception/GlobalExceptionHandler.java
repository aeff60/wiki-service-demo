package com.example.wiki_service.exception;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.example.wiki_service.dto.ErrorResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // จัดการ: ส่ง body มาไม่ถูก validation (เช่น title ว่าง)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationError(MethodArgumentNotValidException ex) {
        List<String> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .toList();

        ErrorResponse response = new ErrorResponse(400, "ข้อมูลไม่ถูกต้อง", errors);
        return ResponseEntity.badRequest().body(response); // 400
    }

    // จัดการ: หา article ไม่เจอ
    @ExceptionHandler(ArticleNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ArticleNotFoundException ex) {
        ErrorResponse response = new ErrorResponse(404, ex.getMessage(), List.of());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response); // 404
    }

    // จัดการ: error อื่นๆ ที่ไม่คาดคิด
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneral(Exception ex) {
        ErrorResponse response = new ErrorResponse(500, "เกิดข้อผิดพลาดภายในระบบ", List.of());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response); // 500
    }
}
