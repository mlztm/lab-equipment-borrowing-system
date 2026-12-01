package com.example.lab2.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BusinessException extends Exception {
    private final List<String> messages;

    public BusinessException(List<String> messages) {
        super(String.join("；", messages));
        this.messages = Collections.unmodifiableList(new ArrayList<>(messages));
    }

    public List<String> getMessages() {
        return messages;
    }
}
