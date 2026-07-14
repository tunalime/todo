package com.tunalime.todo.service;

/**
 * İstenen görev bulunamadığında fırlatılır.
 */
public class TaskNotFoundException extends RuntimeException {

    public TaskNotFoundException(Long id) {
        super("Görev bulunamadı: " + id);
    }
}
