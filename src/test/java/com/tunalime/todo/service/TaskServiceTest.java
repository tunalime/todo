package com.tunalime.todo.service;

import com.tunalime.todo.dto.TaskForm;
import com.tunalime.todo.entity.Priority;
import com.tunalime.todo.entity.Task;
import com.tunalime.todo.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private TaskCreationNotifier creationNotifier;

    @InjectMocks
    private TaskService taskService;

    private TaskForm gecerliForm;

    @BeforeEach
    void setUp() {
        gecerliForm = new TaskForm();
        gecerliForm.setTitle("Rapor hazırla");
        gecerliForm.setDescription("Aylık satış raporu");
        gecerliForm.setDueDate(LocalDate.now().plusDays(3));
        gecerliForm.setPriority(Priority.YUKSEK);
    }

    @Test
    void gecerliFormIleGorevOlusturulurVeBildirimGonderilir() {
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        Task sonuc = taskService.create(gecerliForm);

        assertThat(sonuc.getTitle()).isEqualTo("Rapor hazırla");
        assertThat(sonuc.getPriority()).isEqualTo(Priority.YUKSEK);
        verify(creationNotifier, times(1)).taskCreated(any(Task.class));
    }

    @Test
    void bosBaslikIleGorevOlusturulamaz() {
        gecerliForm.setTitle("   ");

        assertThatThrownBy(() -> taskService.create(gecerliForm))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Başlık");

        verify(taskRepository, never()).save(any());
        verify(creationNotifier, never()).taskCreated(any());
    }

    @Test
    void gecmisSonTarihIleGorevOlusturulamaz() {
        gecerliForm.setDueDate(LocalDate.now().minusDays(1));

        assertThatThrownBy(() -> taskService.create(gecerliForm))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Son tarih");

        verify(taskRepository, never()).save(any());
    }

    @Test
    void baslikVeAciklamaKirpilirVeBosAciklamaNullOlur() {
        gecerliForm.setTitle("  Alışveriş  ");
        gecerliForm.setDescription("   ");
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        ArgumentCaptor<Task> captor = ArgumentCaptor.forClass(Task.class);
        taskService.create(gecerliForm);
        verify(taskRepository).save(captor.capture());

        assertThat(captor.getValue().getTitle()).isEqualTo("Alışveriş");
        assertThat(captor.getValue().getDescription()).isNull();
    }

    @Test
    void tamamlanmaDurumuTersineCevrilir() {
        Task task = new Task();
        task.setId(1L);
        task.setCompleted(false);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        Task sonuc = taskService.toggleCompleted(1L);

        assertThat(sonuc.isCompleted()).isTrue();
    }

    @Test
    void olmayanGorevGuncellenirkenHataFirlatilir() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.update(99L, gecerliForm))
                .isInstanceOf(TaskNotFoundException.class);
    }

    @Test
    void olmayanGorevSilinirkenHataFirlatilir() {
        when(taskRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> taskService.delete(99L))
                .isInstanceOf(TaskNotFoundException.class);
        verify(taskRepository, never()).deleteById(anyLong());
    }

    @Test
    void aktifFiltreSadeceTamamlanmamislariDoner() {
        Task aktif = task("Aktif", false);
        Task tamam = task("Tamam", true);
        when(taskRepository.search("")).thenReturn(List.of(aktif, tamam));

        List<Task> sonuc = taskService.list(TaskFilter.ACTIVE, null, TaskSort.CREATED_DESC);

        assertThat(sonuc).containsExactly(aktif);
    }

    @Test
    void oncelikSiralamasiYuksektenDusugeDizilir() {
        Task dusuk = task("Düşük", false);
        dusuk.setPriority(Priority.DUSUK);
        Task yuksek = task("Yüksek", false);
        yuksek.setPriority(Priority.YUKSEK);
        when(taskRepository.search("")).thenReturn(List.of(dusuk, yuksek));

        List<Task> sonuc = taskService.list(TaskFilter.ALL, null, TaskSort.PRIORITY_DESC);

        assertThat(sonuc).containsExactly(yuksek, dusuk);
    }

    private Task task(String title, boolean completed) {
        Task t = new Task();
        t.setTitle(title);
        t.setCompleted(completed);
        t.setCreatedAt(LocalDateTime.now());
        return t;
    }
}
