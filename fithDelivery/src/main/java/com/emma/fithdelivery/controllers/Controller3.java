package com.emma.fithdelivery.controllers;

import com.emma.fithdelivery.models.Attachment;
import com.emma.fithdelivery.models.AttachmentType;
import com.emma.fithdelivery.models.Message;
import com.emma.fithdelivery.services.AttachmentService;
import com.emma.fithdelivery.services.MessageService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/attachment")
public class Controller3 {
    private final MessageService messageService;
    private final AttachmentService attachmentService;

    public Controller3(MessageService messageService, AttachmentService attachmentService) {
        this.messageService = messageService;
        this.attachmentService = attachmentService;
    }

    private String panel(Model model, Message message, Attachment attachment, boolean entering,
                         String result, boolean error) {
        model.addAttribute("message", message);
        model.addAttribute("attachment", attachment);
        model.addAttribute("buttonEnter", entering);
        model.addAttribute("editAndDelete", !entering);
        model.addAttribute("attachmentTypeOptions", List.of(AttachmentType.values()));
        model.addAttribute("totalAttachments", attachmentService.getTotalByMessageId(message.getMessageId()));
        model.addAttribute("result", result);
        model.addAttribute("isError", error);
        return "view4";
    }

    @GetMapping("/enter")
    public String enter(@RequestParam int id, Model model, RedirectAttributes redirect) {
        Optional<Message> message = messageService.buscar(id);
        if (message.isEmpty()) return missingMessage(redirect, id);
        Attachment attachment = new Attachment();
        attachment.setMessageId(id);
        attachment.setAttachmentDate(LocalDate.now());
        return panel(model, message.get(), attachment, true,
                "The message has " + attachmentService.getTotalByMessageId(id) + " attachment(s)", false);
    }

    private String missingMessage(RedirectAttributes redirect, int id) {
        redirect.addFlashAttribute("result", "No message found with id: " + id);
        redirect.addFlashAttribute("isError", true);
        return "redirect:/request1";
    }

    @PostMapping("/process")
    public String process(@RequestParam String action,
                          @Valid @ModelAttribute("attachment") Attachment attachment,
                          BindingResult bindingResult,
                          Model model,
                          RedirectAttributes redirect) {
        Optional<Message> message = attachment.getMessageId() == null
                ? Optional.empty() : messageService.buscar(attachment.getMessageId());
        if (message.isEmpty()) {
            redirect.addFlashAttribute("result", "Message not found");
            return "redirect:/request1";
        }
        if (bindingResult.hasErrors()) {
            return panel(model, message.get(), attachment, "enter".equals(action), "Correct the form errors", true);
        }
        if ("enter".equals(action)) {
            if (attachment.getAttachmentDate().isBefore(message.get().getSentDate())) {
                return panel(model, message.get(), attachment, true, "Attachment date cannot precede the sent date", true);
            }
            if (attachmentService.existsFileName(attachment.getMessageId(), attachment.getFileName())) {
                return panel(model, message.get(), attachment, true, "This file name is already used", true);
            }
            int id = attachmentService.crear(attachment);
            return panel(model, message.get(), new Attachment(), true, "Attachment created with id: " + id, false);
        }
        Optional<Attachment> current = attachmentService.buscarPorMensajeIdYId(
                attachment.getMessageId(), attachment.getAttachmentId());
        if (current.isEmpty()) {
            return panel(model, message.get(), attachment, false, "Search for the existing attachment first", true);
        }
        String result = "edit".equals(action)
                ? attachmentService.actualizar(attachment, attachment.getAttachmentId())
                : attachmentService.eliminar(attachment.getAttachmentId());
        return panel(model, message.get(), attachment, true, result, false);
    }

    @GetMapping("/list")
    public String list(@RequestParam(defaultValue = "1") int page,
                       @RequestParam(defaultValue = "3") int pageSize,
                       @RequestParam int messageId,
                       Model model,
                       RedirectAttributes redirect) {
        Optional<Message> message = messageService.buscar(messageId);
        if (message.isEmpty()) return missingMessage(redirect, messageId);
        page = Math.max(page, 1);
        pageSize = Math.max(pageSize, 1);
        int total = attachmentService.getTotalByMessageId(messageId);
        model.addAttribute("message", message.get());
        model.addAttribute("attachments", attachmentService.paginateByMessageId(messageId, page - 1, pageSize).getContent());
        model.addAttribute("totalAttachments", total);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", Math.max(1, (int) Math.ceil((double) total / pageSize)));
        model.addAttribute("pageSize", pageSize);
        return "view5";
    }

    @GetMapping("/search")
    public String search(@RequestParam int messageId,
                         @RequestParam int id,
                         Model model,
                         RedirectAttributes redirect) {
        Optional<Message> message = messageService.buscar(messageId);
        if (message.isEmpty()) return missingMessage(redirect, messageId);
        Optional<Attachment> attachment =
                attachmentService.buscarPorMensajeIdYId(messageId, id);
        if (attachment.isEmpty()) {
            Attachment empty = new Attachment();
            empty.setMessageId(messageId);
            empty.setAttachmentDate(LocalDate.now());
            return panel(model, message.get(), empty, true,
                    "The message has no attachment with id: " + id, true);
        }
        return panel(model, message.get(), attachment.get(), false,
                "Found attachment with id: " + id, false);
    }
}
