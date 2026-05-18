package com.example.wiki_service.exception;

public class EmailAlreadyExistsException extends RuntimeException {

    public EmailAlreadyExistsException(String email) {
        super("อีเมล '" + email + "' ถูกใช้งานแล้ว");
    }
}
