package com.emma.fithdelivery.controllers;

import com.emma.fithdelivery.models.Message;
import com.emma.fithdelivery.models.MessageDetail;
import com.emma.fithdelivery.models.PriorityType;
import com.emma.fithdelivery.services.MessageDetailService;
import com.emma.fithdelivery.services.MessageService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/detail")
public class Controller2 {
    private final MessageService messageService;
    private final MessageDetailService detailService;

    public Controller2(MessageService messageService, MessageDetailService detailService) {
        this.messageService = messageService;
        this.detailService = detailService;
    }

    private String panel(Model model, Message message, MessageDetail detail, String result, boolean error) {
        model.addAttribute("message", message);
        model.addAttribute("detail", detail);
        model.addAttribute("exists", detail.getMessageDetailId() != null && detail.getMessageDetailId() > 0);
        model.addAttribute("priorityOptions", java.util.List.of(PriorityType.values()));
        model.addAttribute("result", result);
        model.addAttribute("isError", error);
        return "view3";
    }

    @GetMapping("/enter")
    public String enter(@RequestParam int id, Model model, RedirectAttributes redirect) {
        Optional<Message> message = messageService.buscar(id);
        if (message.isEmpty()) {
            redirect.addFlashAttribute("result", "No message found with id: " + id);
            redirect.addFlashAttribute("isError", true);
            return "redirect:/request1";
        }
        Optional<MessageDetail> detail = detailService.buscarPorMensajeId(id);
        MessageDetail value = detail.orElseGet(() -> {
            MessageDetail newDetail = new MessageDetail();
            newDetail.setMessageId(id);
            return newDetail;
        });
        return panel(model, message.get(), value,
                detail.isPresent() ? "The message already has a detail" : "The message has no detail yet",
                false);
    }

    @PostMapping("/process")
    public String process(@RequestParam String action,
                          @Valid @ModelAttribute("detail") MessageDetail detail,
                          BindingResult bindingResult,
                          Model model,
                          RedirectAttributes redirect) {
        Optional<Message> message = detail.getMessageId() == null
                ? Optional.empty() : messageService.buscar(detail.getMessageId());
        if (message.isEmpty()) {
            redirect.addFlashAttribute("result", "Message not found");
            redirect.addFlashAttribute("isError", true);
            return "redirect:/request1";
        }
        if (bindingResult.hasErrors()) {
            return panel(model, message.get(), detail, "Correct the form errors", true);
        }
        if ("enter".equals(action)) {
            if (detailService.buscarPorMensajeId(detail.getMessageId()).isPresent()) {
                return panel(model, message.get(), detail, "The message already has one detail", true);
            }
            int id = detailService.crear(detail);
            return panel(model, message.get(), detailService.buscar(id).orElse(detail),
                    "Message detail created with id: " + id, false);
        }
        Optional<MessageDetail> current = detailService.buscar(detail.getMessageDetailId());
        if (current.isEmpty() || !current.get().getMessageId().equals(detail.getMessageId())) {
            return panel(model, message.get(), detail, "Search for the existing detail first", true);
        }
        String result = "edit".equals(action)
                ? detailService.actualizar(detail, detail.getMessageDetailId())
                : detailService.eliminar(detail.getMessageDetailId());
        return panel(model, message.get(), detail, result, false);
    }
}
