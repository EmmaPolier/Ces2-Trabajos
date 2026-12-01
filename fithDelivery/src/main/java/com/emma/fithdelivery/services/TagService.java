package com.emma.fithdelivery.services;

import com.emma.fithdelivery.models.Tag;
import com.emma.fithdelivery.repositories.TagRepository;
import com.emma.fithdelivery.repositories.DAO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TagService implements DAO<Tag> {
    private final TagRepository repository;

    public TagService(TagRepository repository) {
        this.repository = repository;
    }

    public List<Tag> list() {
        return repository.findAll();
    }

    public Integer crear(Tag tag) {
        return repository.save(tag).getTagId();
    }

    public Optional<Tag> buscar(Integer id) {
        return repository.findById(id);
    }

    public String actualizar(Tag tag, Integer id) {
        Optional<Tag> existing = repository.findById(id);
        if (existing.isEmpty()) {
            return "Could not find tag with id: " + id;
        }
        Tag value = existing.get();
        value.setTagType(tag.getTagType());
        value.setCreationDate(tag.getCreationDate());
        value.setTagName(tag.getTagName());
        value.setColor(tag.getColor());
        repository.save(value);
        return "Updated tag with id: " + id;
    }

    public String eliminar(Integer id) {
        if (!repository.existsById(id)) {
            return "Could not find tag with id: " + id;
        }
        repository.deleteById(id);
        return "Deleted tag with id: " + id;
    }

    public Integer getTotalElements() {
        return Math.toIntExact(repository.count());
    }

    public Page<Tag> getTagsPaginated(int pageNumber, int pageSize) {
        return repository.findAll(PageRequest.of(pageNumber, pageSize));
    }

    @Override
    public List<Tag> myPagination(int pageNumber, int pageSize) {
        return getTagsPaginated(Math.max(pageNumber - 1, 0), pageSize).getContent();
    }
}
