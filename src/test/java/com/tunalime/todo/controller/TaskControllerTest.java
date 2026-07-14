package com.tunalime.todo.controller;

import com.tunalime.todo.entity.Task;
import com.tunalime.todo.service.TaskFilter;
import com.tunalime.todo.service.TaskService;
import com.tunalime.todo.service.TaskSort;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(TaskController.class)
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TaskService taskService;

    @Test
    void anaSayfaGorevListesiniGosterir() throws Exception {
        when(taskService.list(any(), any(), any())).thenReturn(List.of());
        when(taskService.countActive()).thenReturn(0L);

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attributeExists("tasks", "taskForm", "priorities"));
    }

    @Test
    void gecerliGorevEklendigindeAnaSayfayaYonlendirir() throws Exception {
        when(taskService.create(any())).thenReturn(new Task());

        mockMvc.perform(post("/tasks")
                        .param("title", "Yeni görev")
                        .param("priority", "ORTA"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        verify(taskService).create(any());
    }

    @Test
    void bosBaslikliGorevFormHatasiIleListeyeDoner() throws Exception {
        when(taskService.list(any(), any(), any())).thenReturn(List.of());
        when(taskService.countActive()).thenReturn(0L);

        mockMvc.perform(post("/tasks")
                        .param("title", "")
                        .param("priority", "ORTA"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attributeHasFieldErrors("taskForm", "title"));

        verify(taskService, never()).create(any());
    }

    @Test
    void gecmisSonTarihliGorevFormHatasiIleListeyeDoner() throws Exception {
        when(taskService.list(any(), any(), any())).thenReturn(List.of());
        when(taskService.countActive()).thenReturn(0L);

        mockMvc.perform(post("/tasks")
                        .param("title", "Görev")
                        .param("dueDate", "2000-01-01")
                        .param("priority", "ORTA"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("taskForm", "dueDate"));

        verify(taskService, never()).create(any());
    }

    @Test
    void gorevTamamlandiIsaretlenirVeYonlendirir() throws Exception {
        Task task = new Task();
        task.setCompleted(true);
        when(taskService.toggleCompleted(anyLong())).thenReturn(task);

        mockMvc.perform(post("/tasks/1/toggle"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        verify(taskService).toggleCompleted(1L);
    }
}
