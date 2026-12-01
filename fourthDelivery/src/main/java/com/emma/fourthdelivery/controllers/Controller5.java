package com.emma.fourthdelivery.controllers;

import com.emma.fourthdelivery.models.*;
import com.emma.fourthdelivery.repositories.MessageRepository;
import com.emma.fourthdelivery.repositories.MessageTagRepository;
import com.emma.fourthdelivery.repositories.TagRepository;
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
    private final MessageRepository messageRepository;
    private final TagRepository tagRepository;
    private final MessageTagRepository messageTagRepository;

    public Controller5(MessageRepository messageRepository, TagRepository tagRepository,
                       MessageTagRepository messageTagRepository) {
        this.messageRepository = messageRepository;
        this.tagRepository = tagRepository;
        this.messageTagRepository = messageTagRepository;
    }

    private String panel(Model model, Message message, MessageTag assignment, boolean entering,
                         String result, boolean error) {
        model.addAttribute("message", message);
        model.addAttribute("assignment", assignment);
        model.addAttribute("entering", entering);
        model.addAttribute("tags", tagRepository.list());
        model.addAttribute("assignmentTypeOptions", List.of(AssignmentType.values()));
        model.addAttribute("assignmentStatusOptions", List.of(AssignmentStatus.values()));
        model.addAttribute("totalTags", messageTagRepository.getTotalByMessageId(message.getMessageId()));
        model.addAttribute("result", result);
        model.addAttribute("isError", error);
        return "view7";
    }

    @GetMapping("/panel")
    public String panel(@RequestParam int messageId, Model model, RedirectAttributes redirect) {
        Optional<Message> message = messageRepository.buscar(messageId);
        if (message.isEmpty()) return missingMessage(redirect, messageId);
        MessageTag assignment = new MessageTag();
        assignment.setMessageId(messageId);
        assignment.setAssignmentDate(LocalDate.now());
        int total = messageTagRepository.getTotalByMessageId(messageId);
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
        Optional<Message> message = messageRepository.buscar(messageId);
        if (message.isEmpty()) return missingMessage(redirect, messageId);
        Optional<MessageTag> assignment = messageTagRepository.findByMessageIdAndTagId(messageId, tagId);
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
        Optional<Message> message = messageRepository.buscar(assignment.getMessageId());
        if (message.isEmpty()) {
            redirect.addFlashAttribute("result", "Message not found");
            return "redirect:/request1";
        }
        if (bindingResult.hasErrors()) {
            return panel(model, message.get(), assignment, "enter".equals(action), "Correct the form errors", true);
        }
        if ("enter".equals(action)) {
            if (tagRepository.buscar(assignment.getTagId()).isEmpty()) {
                return panel(model, message.get(), assignment, true, "Tag not found", true);
            }
            if (messageTagRepository.findByMessageIdAndTagId(
                    assignment.getMessageId(), assignment.getTagId()).isPresent()) {
                return panel(model, message.get(), assignment, true, "Tag is already assigned", true);
            }
            int id = messageTagRepository.crear(assignment);
            return panel(model, message.get(), new MessageTag(), true,
                    "Tag assigned with relationship id: " + id, false);
        }
        Optional<MessageTag> current = messageTagRepository.buscar(assignment.getMessageTagId());
        if (current.isEmpty() || !current.get().getMessageId().equals(assignment.getMessageId())) {
            return panel(model, message.get(), assignment, false, "Search for the assignment first", true);
        }
        String result = "edit".equals(action)
                ? messageTagRepository.actualizar(assignment, assignment.getMessageTagId())
                : messageTagRepository.eliminar(assignment.getMessageTagId());
        return panel(model, message.get(), assignment, true, result, false);
    }

    @GetMapping("/tags")
    public String tags(@RequestParam(defaultValue = "1") int page,
                       @RequestParam(defaultValue = "3") int pageSize,
                       @RequestParam int messageId,
                       Model model,
                       RedirectAttributes redirect) {
        Optional<Message> message = messageRepository.buscar(messageId);
        if (message.isEmpty()) return missingMessage(redirect, messageId);
        page = Math.max(page, 1);
        pageSize = Math.max(pageSize, 1);
        int total = messageTagRepository.getTotalByMessageId(messageId);
        model.addAttribute("message", message.get());
        model.addAttribute("assignments", messageTagRepository.paginateByMessageId(messageId, page, pageSize));
        model.addAttribute("totalTags", total);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", Math.max(1, (int) Math.ceil((double) total / pageSize)));
        model.addAttribute("pageSize", pageSize);
        return "view9";
    }
}
