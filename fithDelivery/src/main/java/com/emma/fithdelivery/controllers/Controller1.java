package com.emma.fithdelivery.controllers;

import com.emma.fithdelivery.models.Message;
import com.emma.fithdelivery.models.MessageStatus;
import com.emma.fithdelivery.models.MessageType;
import com.emma.fithdelivery.services.MessageService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Controller
public class Controller1 {
    private final MessageService messageService;

    public Controller1(MessageService messageService) {
        this.messageService = messageService;
    }

    private void loadPanel(Model model, Message message, boolean entering, String result, boolean error) {
        model.addAttribute("message", message);
        model.addAttribute("buttonEnter", entering);
        model.addAttribute("editAndDelete", !entering);
        model.addAttribute("messageTypeOptions", List.of(MessageType.values()));
        model.addAttribute("messageStatusOptions", List.of(MessageStatus.values()));
        model.addAttribute("result", result);
        model.addAttribute("isError", error);
    }

    @GetMapping({"/", "/request1"})
    public String request1(Model model) {
        Message message = new Message();
        message.setSentDate(LocalDate.now());
        loadPanel(model, message, true, (String) model.getAttribute("result"),
                Boolean.TRUE.equals(model.getAttribute("isError")));
        return "view1";
    }

    @PostMapping("/searchMessage")
    public String searchMessage(@RequestParam Integer id, Model model) {
        Optional<Message> found = messageService.buscar(id);
        if (found.isEmpty()) {
            Message message = new Message();
            message.setSentDate(LocalDate.now());
            loadPanel(model, message, true, "No message found with id: " + id, true);
        } else {
            loadPanel(model, found.get(), false, "Found message: " + found.get().getSubject(), false);
        }
        return "view1";
    }

    @PostMapping("/processMessage")
    public String processMessage(@RequestParam String action,
                                 @Valid @ModelAttribute("message") Message message,
                                 BindingResult bindingResult,
                                 Model model) {
        if (bindingResult.hasErrors()) {
            loadPanel(model, message, "enter".equals(action), "Correct the form errors", true);
            return "view1";
        }
        if ("enter".equals(action)) {
            int id = messageService.crear(message);
            loadPanel(model, new Message(), true, "Message created with id: " + id, false);
        } else if ("edit".equals(action) || "delete".equals(action)) {
            if (messageService.buscar(message.getMessageId()).isEmpty()) {
                loadPanel(model, new Message(), true, "Search for an existing message first", true);
            } else if ("edit".equals(action)) {
                loadPanel(model, new Message(), true, messageService.actualizar(message, message.getMessageId()), false);
            } else {
                loadPanel(model, new Message(), true, messageService.eliminar(message.getMessageId()), false);
            }
        }
        return "view1";
    }

    @GetMapping("/messages")
    public String getMessages(@RequestParam(defaultValue = "1") int page,
                              @RequestParam(defaultValue = "3") int pageSize,
                              Model model) {
        page = Math.max(page, 1);
        pageSize = Math.max(pageSize, 1);
        int total = messageService.getTotalElements();
        model.addAttribute("messages", messageService.getMessagesPaginated(page - 1, pageSize).getContent());
        model.addAttribute("totalMessages", total);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", Math.max(1, (int) Math.ceil((double) total / pageSize)));
        model.addAttribute("pageSize", pageSize);
        return "view2";
    }
}
