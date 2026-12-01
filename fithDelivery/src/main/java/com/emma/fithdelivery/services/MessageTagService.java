package com.emma.fithdelivery.services;

import com.emma.fithdelivery.models.MessageTag;
import com.emma.fithdelivery.repositories.MessageTagRepository;
import com.emma.fithdelivery.repositories.DAO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.List;

@Service
public class MessageTagService implements DAO<MessageTag> {
    private final MessageTagRepository repository;

    public MessageTagService(MessageTagRepository repository) {
        this.repository = repository;
    }

    public Integer crear(MessageTag assignment) {
        return repository.save(assignment).getMessageTagId();
    }

    public Optional<MessageTag> buscar(Integer id) {
        return repository.findById(id);
    }

    public Optional<MessageTag> buscarPorMensajeIdYTagId(Integer messageId, Integer tagId) {
        Optional<MessageTag> assignment = repository.findByMessageIdAndTagId(messageId, tagId);
        assignment.ifPresent(this::populateDisplayFields);
        return assignment;
    }

    private void populateDisplayFields(MessageTag assignment) {
        if (assignment.getMessage() != null) {
            assignment.setMessageSubject(assignment.getMessage().getSubject());
        }
        if (assignment.getTag() != null) {
            assignment.setTagName(assignment.getTag().getTagName());
        }
    }

    public String actualizar(MessageTag assignment, Integer id) {
        Optional<MessageTag> existing = repository.findById(id);
        if (existing.isEmpty()) {
            return "Could not find message-tag relationship with id: " + id;
        }
        MessageTag value = existing.get();
        value.setAssignmentType(assignment.getAssignmentType());
        value.setAssignmentDate(assignment.getAssignmentDate());
        value.setStatus(assignment.getStatus());
        repository.save(value);
        return "Updated message-tag relationship with id: " + id;
    }

    public String eliminar(Integer id) {
        if (!repository.existsById(id)) {
            return "Could not find message-tag relationship with id: " + id;
        }
        repository.deleteById(id);
        return "Deleted message-tag relationship with id: " + id;
    }

    public Integer getTotalByMessageId(Integer messageId) {
        return repository.countByMessageId(messageId);
    }

    public Integer getTotalByTagId(Integer tagId) {
        return repository.countByTagId(tagId);
    }

    public Page<MessageTag> paginateByMessageId(Integer messageId, int pageNumber, int pageSize) {
        return repository.findByMessageIdOrderByMessageTagIdDesc(
                messageId, PageRequest.of(pageNumber, pageSize));
    }

    public Page<MessageTag> paginateByTagId(Integer tagId, int pageNumber, int pageSize) {
        return repository.findByTagIdOrderByMessageTagIdDesc(
                tagId, PageRequest.of(pageNumber, pageSize));
    }

    @Override
    public List<MessageTag> list() {
        return repository.findAll();
    }

    @Override
    public Integer getTotalElements() {
        return Math.toIntExact(repository.count());
    }

    @Override
    public List<MessageTag> myPagination(int pageNumber, int pageSize) {
        return repository.findAll(org.springframework.data.domain.PageRequest.of(
                Math.max(pageNumber - 1, 0), pageSize)).getContent();
    }
}
