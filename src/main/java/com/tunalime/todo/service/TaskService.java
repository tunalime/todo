package com.tunalime.todo.service;

import com.tunalime.todo.dto.TaskForm;
import com.tunalime.todo.entity.Priority;
import com.tunalime.todo.entity.Task;
import com.tunalime.todo.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
@Transactional
public class TaskService {

    private final TaskRepository taskRepository;
    private final TaskCreationNotifier creationNotifier;

    public TaskService(TaskRepository taskRepository, TaskCreationNotifier creationNotifier) {
        this.taskRepository = taskRepository;
        this.creationNotifier = creationNotifier;
    }

    /**
     * Yeni görev oluşturur. Başlık zorunlu, son tarih geçmişte olamaz kuralları burada da
     * güvence altına alınır (form doğrulamasına ek olarak servis katmanı savunması).
     */
    public Task create(TaskForm form) {
        validateBusinessRules(form);

        Task task = new Task();
        applyForm(task, form);
        Task saved = taskRepository.save(task);

        creationNotifier.taskCreated(saved);
        return saved;
    }

    /**
     * Var olan görevi günceller: başlık, açıklama, son tarih, öncelik, kategori.
     */
    public Task update(Long id, TaskForm form) {
        validateBusinessRules(form);

        Task task = getById(id);
        applyForm(task, form);
        return taskRepository.save(task);
    }

    /**
     * Görevi tamamlandı/tamamlanmadı arasında değiştirir.
     */
    public Task toggleCompleted(Long id) {
        Task task = getById(id);
        task.setCompleted(!task.isCompleted());
        return taskRepository.save(task);
    }

    public void delete(Long id) {
        if (!taskRepository.existsById(id)) {
            throw new TaskNotFoundException(id);
        }
        taskRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Task getById(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
    }

    /**
     * Filtre, arama ve sıralamayı birlikte uygular.
     */
    @Transactional(readOnly = true)
    public List<Task> list(TaskFilter filter, String keyword, TaskSort sort) {
        List<Task> tasks = taskRepository.search(keyword == null ? "" : keyword.trim());

        List<Task> filtered = tasks.stream()
                .filter(t -> switch (filter == null ? TaskFilter.ALL : filter) {
                    case ALL -> true;
                    case ACTIVE -> !t.isCompleted();
                    case COMPLETED -> t.isCompleted();
                })
                .sorted(comparatorFor(sort))
                .toList();

        return filtered;
    }

    @Transactional(readOnly = true)
    public long countActive() {
        return taskRepository.findByCompleted(false).size();
    }

    private Comparator<Task> comparatorFor(TaskSort sort) {
        return switch (sort == null ? TaskSort.CREATED_DESC : sort) {
            case CREATED_DESC -> Comparator.comparing(Task::getCreatedAt).reversed();
            case DUE_DATE_ASC -> Comparator.comparing(Task::getDueDate,
                    Comparator.nullsLast(Comparator.naturalOrder()));
            case PRIORITY_DESC -> Comparator.comparingInt((Task t) -> t.getPriority().getWeight())
                    .reversed();
        };
    }

    private void applyForm(Task task, TaskForm form) {
        task.setTitle(form.getTitle().trim());
        task.setDescription(StringUtils.hasText(form.getDescription())
                ? form.getDescription().trim() : null);
        task.setDueDate(form.getDueDate());
        task.setPriority(form.getPriority() == null ? Priority.ORTA : form.getPriority());
        task.setCategory(StringUtils.hasText(form.getCategory())
                ? form.getCategory().trim() : null);
    }

    private void validateBusinessRules(TaskForm form) {
        if (!StringUtils.hasText(form.getTitle())) {
            throw new IllegalArgumentException("Başlık boş bırakılamaz.");
        }
        if (form.getDueDate() != null && form.getDueDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Son tarih geçmişte bir tarih olamaz.");
        }
    }
}
