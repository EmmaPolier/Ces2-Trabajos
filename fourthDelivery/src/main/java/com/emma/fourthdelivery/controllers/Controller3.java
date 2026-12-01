package com.emma.fourthdelivery.controllers;

import com.emma.fourthdelivery.models.Attachment;
import com.emma.fourthdelivery.models.AttachmentType;
import com.emma.fourthdelivery.models.Message;
import com.emma.fourthdelivery.repositories.AttachmentRepository;
import com.emma.fourthdelivery.repositories.MessageRepository;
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
    private final MessageRepository messageRepository;
    private final AttachmentRepository attachmentRepository;

    public Controller3(MessageRepository messageRepository, AttachmentRepository attachmentRepository) {
        this.messageRepository = messageRepository;
        this.attachmentRepository = attachmentRepository;
    }

    private String panel(Model model, Message message, Attachment attachment, boolean entering,
                         String result, boolean error) {
        model.addAttribute("message", message);
        model.addAttribute("attachment", attachment);
        model.addAttribute("buttonEnter", entering);
        model.addAttribute("editAndDelete", !entering);
        model.addAttribute("attachmentTypeOptions", List.of(AttachmentType.values()));
        model.addAttribute("totalAttachments", attachmentRepository.getTotalByMessageId(message.getMessageId()));
        model.addAttribute("result", result);
        model.addAttribute("isError", error);
        return "view4";
    }

    @GetMapping("/enter")
    public String enter(@RequestParam int id, Model model, RedirectAttributes redirect) {
        Optional<Message> message = messageRepository.buscar(id);
        if (message.isEmpty()) return missingMessage(redirect, id);
        Attachment attachment = new Attachment();
        attachment.setMessageId(id);
        attachment.setAttachmentDate(LocalDate.now());
        return panel(model, message.get(), attachment, true,
                "The message has " + attachmentRepository.getTotalByMessageId(id) + " attachment(s)", false);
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
                ? Optional.empty() : messageRepository.buscar(attachment.getMessageId());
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
            if (attachmentRepository.existsFileName(attachment.getMessageId(), attachment.getFileName(), 0)) {
                return panel(model, message.get(), attachment, true, "This file name is already used", true);
            }
            int id = attachmentRepository.crear(attachment);
            return panel(model, message.get(), new Attachment(), true, "Attachment created with id: " + id, false);
        }
        Optional<Attachment> current = attachmentRepository.findByMessageIdAndId(
                attachment.getMessageId(), attachment.getAttachmentId());
        if (current.isEmpty()) {
            return panel(model, message.get(), attachment, false, "Search for the existing attachment first", true);
        }
        String result = "edit".equals(action)
                ? attachmentRepository.actualizar(attachment, attachment.getAttachmentId())
                : attachmentRepository.eliminar(attachment.getAttachmentId());
        return panel(model, message.get(), attachment, true, result, false);
    }

    @GetMapping("/list")
    public String list(@RequestParam(defaultValue = "1") int page,
                       @RequestParam(defaultValue = "3") int pageSize,
                       @RequestParam int messageId,
                       Model model,
                       RedirectAttributes redirect) {
        Optional<Message> message = messageRepository.buscar(messageId);
        if (message.isEmpty()) return missingMessage(redirect, messageId);
        page = Math.max(page, 1);
        pageSize = Math.max(pageSize, 1);
        int total = attachmentRepository.getTotalByMessageId(messageId);
        model.addAttribute("message", message.get());
        model.addAttribute("attachments", attachmentRepository.paginateByMessageId(messageId, page, pageSize));
        model.addAttribute("totalAttachments", total);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", Math.max(1, (int) Math.ceil((double) total / pageSize)));
        model.addAttribute("pageSize", pageSize);
        return "view5";
    }
}
