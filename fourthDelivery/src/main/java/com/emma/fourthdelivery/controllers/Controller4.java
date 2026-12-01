package com.emma.fourthdelivery.controllers;

import com.emma.fourthdelivery.models.Tag;
import com.emma.fourthdelivery.models.TagType;
import com.emma.fourthdelivery.repositories.MessageTagRepository;
import com.emma.fourthdelivery.repositories.TagRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/tag")
public class Controller4 {
    private final TagRepository tagRepository;
    private final MessageTagRepository messageTagRepository;

    public Controller4(TagRepository tagRepository, MessageTagRepository messageTagRepository) {
        this.tagRepository = tagRepository;
        this.messageTagRepository = messageTagRepository;
    }

    private String panel(Model model, Tag tag, boolean entering, int page, int pageSize,
                         String result, boolean error) {
        int total = tagRepository.getTotalElements();
        model.addAttribute("tag", tag);
        model.addAttribute("buttonEnter", entering);
        model.addAttribute("editAndDelete", !entering);
        model.addAttribute("tagTypeOptions", List.of(TagType.values()));
        model.addAttribute("tags", tagRepository.myPagination(page, pageSize));
        model.addAttribute("totalTags", total);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", Math.max(1, (int) Math.ceil((double) total / pageSize)));
        model.addAttribute("pageSize", pageSize);
        model.addAttribute("result", result);
        model.addAttribute("isError", error);
        return "view6";
    }

    @GetMapping("/request")
    public String request(@RequestParam(defaultValue = "1") int page,
                          @RequestParam(defaultValue = "3") int pageSize,
                          Model model) {
        Tag tag = new Tag();
        tag.setCreationDate(LocalDate.now());
        return panel(model, tag, true, Math.max(page, 1), Math.max(pageSize, 1), null, false);
    }

    @PostMapping("/search")
    public String search(@RequestParam(defaultValue = "1") int page,
                         @RequestParam(defaultValue = "3") int pageSize,
                         @RequestParam int id,
                         Model model) {
        Optional<Tag> tag = tagRepository.buscar(id);
        if (tag.isEmpty()) {
            return panel(model, new Tag(), true, page, pageSize, "No tag found with id: " + id, true);
        }
        return panel(model, tag.get(), false, page, pageSize, "Found tag: " + tag.get().getTagName(), false);
    }

    @PostMapping("/process")
    public String process(@RequestParam(defaultValue = "1") int page,
                          @RequestParam(defaultValue = "3") int pageSize,
                          @RequestParam String action,
                          @Valid @ModelAttribute("tag") Tag tag,
                          BindingResult bindingResult,
                          Model model) {
        if (bindingResult.hasErrors()) {
            return panel(model, tag, "enter".equals(action), page, pageSize, "Correct the form errors", true);
        }
        if ("enter".equals(action)) {
            int id = tagRepository.crear(tag);
            return panel(model, new Tag(), true, page, pageSize, "Tag created with id: " + id, false);
        }
        if (tagRepository.buscar(tag.getTagId()).isEmpty()) {
            return panel(model, new Tag(), true, page, pageSize, "Search for an existing tag first", true);
        }
        String result = "edit".equals(action)
                ? tagRepository.actualizar(tag, tag.getTagId())
                : tagRepository.eliminar(tag.getTagId());
        return panel(model, new Tag(), true, page, pageSize, result, false);
    }

    @GetMapping("/messages")
    public String messages(@RequestParam(defaultValue = "1") int page,
                           @RequestParam(defaultValue = "3") int pageSize,
                           @RequestParam int tagId,
                           Model model) {
        Optional<Tag> tag = tagRepository.buscar(tagId);
        if (tag.isEmpty()) return panel(model, new Tag(), true, 1, 3, "No tag found", true);
        page = Math.max(page, 1);
        pageSize = Math.max(pageSize, 1);
        int total = messageTagRepository.getTotalByTagId(tagId);
        model.addAttribute("tag", tag.get());
        model.addAttribute("assignments", messageTagRepository.paginateByTagId(tagId, page, pageSize));
        model.addAttribute("totalMessages", total);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", Math.max(1, (int) Math.ceil((double) total / pageSize)));
        model.addAttribute("pageSize", pageSize);
        return "view8";
    }
}
