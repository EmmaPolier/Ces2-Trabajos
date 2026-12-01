package com.emma.fithdelivery.controllers;

import com.emma.fithdelivery.models.*;
import com.emma.fithdelivery.services.MessageService;
import com.emma.fithdelivery.services.MessageTagService;
import com.emma.fithdelivery.services.TagService;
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
@RequestMapping("/assignment")
public class Controller5 {
    private final MessageService messageService;
    private final TagService tagService;
    private final MessageTagService messageTagService;

    public Controller5(MessageService messageService, TagService tagService,
                       MessageTagService messageTagService) {
        this.messageService = messageService;
        this.tagService = tagService;
        this.messageTagService = messageTagService;
    }

    private String panel(Model model, Message message, MessageTag assignment, boolean entering,
                         String result, boolean error) {
        model.addAttribute("message", message);
        model.addAttribute("assignment", assignment);
        model.addAttribute("entering", entering);
        model.addAttribute("tags", tagService.list());
        model.addAttribute("assignmentTypeOptions", List.of(AssignmentType.values()));
        model.addAttribute("assignmentStatusOptions", List.of(AssignmentStatus.values()));
        model.addAttribute("totalTags", messageTagService.getTotalByMessageId(message.getMessageId()));
        model.addAttribute("result", result);
        model.addAttribute("isError", error);
        return "view7";
    }

    @GetMapping("/panel")
    public String panel(@RequestParam int messageId, Model model, RedirectAttributes redirect) {
        Optional<Message> message = messageService.buscar(messageId);
        if (message.isEmpty()) return missingMessage(redirect, messageId);
        MessageTag assignment = new MessageTag();
        assignment.setMessageId(messageId);
        assignment.setAssignmentDate(LocalDate.now());
        int total = messageTagService.getTotalByMessageId(messageId);
        return panel(model, message.get(), assignment, true,
                "The message has " + total + " tag(s)", false);
    }

    private String missingMessage(RedirectAttributes redirect, int messageId) {
        redirect.addFlashAttribute("result", "No message found with id: " + messageId);
        redirect.addFlashAttribute("isError", true);
        return "redirect:/request1";
    }

    @GetMapping("/search")
    public String search(@RequestParam int messageId, @RequestParam int tagId,
                         Model model, RedirectAttributes redirect) {
        Optional<Message> message = messageService.buscar(messageId);
        if (message.isEmpty()) return missingMessage(redirect, messageId);
        Optional<MessageTag> assignment = messageTagService.buscarPorMensajeIdYTagId(messageId, tagId);
        if (assignment.isPresent()) {
            return panel(model, message.get(), assignment.get(), false,
                    "The message has tag id: " + tagId, false);
        }
        MessageTag newAssignment = new MessageTag();
        newAssignment.setMessageId(messageId);
        newAssignment.setTagId(tagId);
        newAssignment.setAssignmentDate(LocalDate.now());
        return panel(model, message.get(), newAssignment, true,
                "The tag is not assigned to this message", true);
    }

    @PostMapping("/process")
    public String process(@RequestParam String action,
                          @Valid @ModelAttribute("assignment") MessageTag assignment,
                          BindingResult bindingResult,
                          Model model,
                          RedirectAttributes redirect) {
        if (assignment.getMessageId() == null) {
            redirect.addFlashAttribute("result", "Message not found");
            redirect.addFlashAttribute("isError", true);
            return "redirect:/request1";
        }
        Optional<Message> message = messageService.buscar(assignment.getMessageId());
        if (message.isEmpty()) {
            redirect.addFlashAttribute("result", "Message not found");
            redirect.addFlashAttribute("isError", true);
            return "redirect:/request1";
        }
        if (bindingResult.hasErrors()) {
            return panel(model, message.get(), assignment, "enter".equals(action), "Correct the form errors", true);
        }
        if ("enter".equals(action)) {
            if (tagService.buscar(assignment.getTagId()).isEmpty()) {
                return panel(model, message.get(), assignment, true, "Tag not found", true);
            }
            if (messageTagService.buscarPorMensajeIdYTagId(
                    assignment.getMessageId(), assignment.getTagId()).isPresent()) {
                return panel(model, message.get(), assignment, true, "Tag is already assigned", true);
            }
            int id = messageTagService.crear(assignment);
            MessageTag newAssignment = new MessageTag();
            newAssignment.setMessageId(message.get().getMessageId());
            newAssignment.setAssignmentDate(LocalDate.now());
            return panel(model, message.get(), newAssignment, true,
                    "Tag assigned with relationship id: " + id, false);
        }
        Optional<MessageTag> current = messageTagService.buscar(assignment.getMessageTagId());
        if (current.isEmpty() || !current.get().getMessageId().equals(assignment.getMessageId())) {
            return panel(model, message.get(), assignment, false, "Search for the assignment first", true);
        }
        String result = "edit".equals(action)
                ? messageTagService.actualizar(assignment, assignment.getMessageTagId())
                : messageTagService.eliminar(assignment.getMessageTagId());
        return panel(model, message.get(), assignment, true, result, false);
    }

    @GetMapping("/tags")
    public String tags(@RequestParam(defaultValue = "1") int page,
                       @RequestParam(defaultValue = "3") int pageSize,
                       @RequestParam int messageId,
                       Model model,
                       RedirectAttributes redirect) {
        Optional<Message> message = messageService.buscar(messageId);
        if (message.isEmpty()) return missingMessage(redirect, messageId);
        page = Math.max(page, 1);
        pageSize = Math.max(pageSize, 1);
        int total = messageTagService.getTotalByMessageId(messageId);
        model.addAttribute("message", message.get());
        model.addAttribute("assignments", messageTagService.paginateByMessageId(messageId, page - 1, pageSize).getContent());
        model.addAttribute("totalTags", total);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", Math.max(1, (int) Math.ceil((double) total / pageSize)));
        model.addAttribute("pageSize", pageSize);
        return "view9";
    }
}
