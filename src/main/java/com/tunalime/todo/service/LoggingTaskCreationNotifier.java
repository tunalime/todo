package com.tunalime.todo.service;

import com.tunalime.todo.entity.Task;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Varsayılan bildirim: görev açılışını uygulama loguna yazar.
 * Mikroservis eklendiğinde bunun yerine HTTP çağrısı yapan bir implementasyon kullanılabilir.
 */
@Component
public class LoggingTaskCreationNotifier implements TaskCreationNotifier {

    private static final Logger log = LoggerFactory.getLogger(LoggingTaskCreationNotifier.class);

    @Override
    public void taskCreated(Task task) {
        log.info("Yeni görev açıldı: id={} başlık='{}' öncelik={}",
                task.getId(), task.getTitle(), task.getPriority());
    }
}
