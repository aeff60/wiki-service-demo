package com.example.wiki_service.exception;

public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException() {
        super("อีเมลหรือรหัสผ่านไม่ถูกต้อง");
    }
}
