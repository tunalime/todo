package com.tunalime.todo.controller;

import com.tunalime.todo.dto.TaskForm;
import com.tunalime.todo.entity.Priority;
import com.tunalime.todo.entity.Task;
import com.tunalime.todo.service.TaskFilter;
import com.tunalime.todo.service.TaskService;
import com.tunalime.todo.service.TaskSort;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping("/")
    public String list(@RequestParam(defaultValue = "ALL") TaskFilter filter,
                       @RequestParam(required = false) String keyword,
                       @RequestParam(defaultValue = "CREATED_DESC") TaskSort sort,
                       Model model) {
        List<Task> tasks = taskService.list(filter, keyword, sort);

        model.addAttribute("tasks", tasks);
        model.addAttribute("activeCount", taskService.countActive());
        model.addAttribute("filter", filter);
        model.addAttribute("sort", sort);
        model.addAttribute("keyword", keyword);
        model.addAttribute("priorities", Priority.values());
        if (!model.containsAttribute("taskForm")) {
            model.addAttribute("taskForm", new TaskForm());
        }
        return "index";
    }

    @PostMapping("/tasks")
    public String create(@Valid @ModelAttribute("taskForm") TaskForm taskForm,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            populateListForForm(model);
            model.addAttribute("openForm", true);
            return "index";
        }
        taskService.create(taskForm);
        redirectAttributes.addFlashAttribute("successMessage", "Görev eklendi.");
        return "redirect:/";
    }

    @GetMapping("/tasks/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Task task = taskService.getById(id);
        model.addAttribute("taskForm", toForm(task));
        model.addAttribute("editing", true);
        model.addAttribute("priorities", Priority.values());
        return "edit";
    }

    @PostMapping("/tasks/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("taskForm") TaskForm taskForm,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("editing", true);
            model.addAttribute("priorities", Priority.values());
            return "edit";
        }
        taskService.update(id, taskForm);
        redirectAttributes.addFlashAttribute("successMessage", "Görev güncellendi.");
        return "redirect:/";
    }

    @PostMapping("/tasks/{id}/toggle")
    public String toggle(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Task task = taskService.toggleCompleted(id);
        redirectAttributes.addFlashAttribute("successMessage",
                task.isCompleted() ? "Görev tamamlandı olarak işaretlendi."
                        : "Görev tekrar aktif yapıldı.");
        return "redirect:/";
    }

    @PostMapping("/tasks/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        taskService.delete(id);
        redirectAttributes.addFlashAttribute("successMessage", "Görev silindi.");
        return "redirect:/";
    }

    private void populateListForForm(Model model) {
        model.addAttribute("tasks", taskService.list(TaskFilter.ALL, null, TaskSort.CREATED_DESC));
        model.addAttribute("activeCount", taskService.countActive());
        model.addAttribute("filter", TaskFilter.ALL);
        model.addAttribute("sort", TaskSort.CREATED_DESC);
        model.addAttribute("priorities", Priority.values());
    }

    private TaskForm toForm(Task task) {
        TaskForm form = new TaskForm();
        form.setId(task.getId());
        form.setTitle(task.getTitle());
        form.setDescription(task.getDescription());
        form.setDueDate(task.getDueDate());
        form.setPriority(task.getPriority());
        form.setCategory(task.getCategory());
        return form;
    }
}
