package com.emma.fithdelivery.config;

import com.emma.fithdelivery.models.Tag;
import com.emma.fithdelivery.models.TagType;
import com.emma.fithdelivery.services.TagService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;

@Configuration
public class TagDataInitializer {

    @Bean
    public CommandLineRunner addExampleTags(TagService tagService) {
        return args -> {
            if (tagService.getTotalElements() > 0) {
                return;
            }

            LocalDate today = LocalDate.now();

            tagService.crear(new Tag(TagType.CATEGORY, today, "Important", "#DC3545"));
            tagService.crear(new Tag(TagType.TOPIC, today, "Work", "#315C99"));
            tagService.crear(new Tag(TagType.PROJECT, today, "Project Alpha", "#198754"));
            tagService.crear(new Tag(TagType.DEPARTMENT, today, "Support", "#FD7E14"));
            tagService.crear(new Tag(TagType.PRIORITY, today, "Urgent", "#6F42C1"));
        };
    }
}
