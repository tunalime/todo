package com.tunalime.todo.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class TaskTest {

    @Test
    void gecmisTarihliVeTamamlanmamisGorevGecikmisSayilir() {
        Task task = new Task();
        task.setDueDate(LocalDate.now().minusDays(1));
        task.setCompleted(false);

        assertThat(task.isOverdue()).isTrue();
    }

    @Test
    void tamamlanmisGorevGecikmisSayilmaz() {
        Task task = new Task();
        task.setDueDate(LocalDate.now().minusDays(3));
        task.setCompleted(true);

        assertThat(task.isOverdue()).isFalse();
    }

    @Test
    void sonTarihiOlmayanGorevGecikmisSayilmaz() {
        Task task = new Task();
        task.setDueDate(null);

        assertThat(task.isOverdue()).isFalse();
    }

    @Test
    void gelecekTarihliGorevGecikmisSayilmaz() {
        Task task = new Task();
        task.setDueDate(LocalDate.now().plusDays(2));

        assertThat(task.isOverdue()).isFalse();
    }
}
