package com.tunalime.todo.service;

import com.tunalime.todo.entity.Task;

/**
 * Yeni görev açıldığında haberdar edilen bileşen.
 * İleride eklenecek "görev açılış loglama" mikroservisi bu arayüzü uygulayacak;
 * şimdilik varsayılan implementasyon sadece uygulama loguna yazar.
 */
public interface TaskCreationNotifier {

    void taskCreated(Task task);
}
