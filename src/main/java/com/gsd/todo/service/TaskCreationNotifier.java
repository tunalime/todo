package com.gsd.todo.service;

import com.gsd.todo.entity.Task;

/**
 * Yeni görev açıldığında haberdar edilen bileşen.
 * İleride eklenecek "görev açılış loglama" mikroservisi bu arayüzü uygulayacak;
 * şimdilik varsayılan implementasyon sadece uygulama loguna yazar.
 */
public interface TaskCreationNotifier {

    void taskCreated(Task task);
}
