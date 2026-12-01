package com.emma.fithdelivery.services;

import com.emma.fithdelivery.models.Message;
import com.emma.fithdelivery.repositories.MessageRepository;
import com.emma.fithdelivery.repositories.DAO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.List;

@Service
public class MessageService implements DAO<Message> {
    private final MessageRepository repository;

    public MessageService(MessageRepository repository) {
        this.repository = repository;
    }

    public Integer crear(Message message) {
        return repository.save(message).getMessageId();
    }
    
    @Override
    public List<Message> list() {
        return repository.findAll();
    }

    @Override
    public List<Message> myPagination(int pageNumber, int pageSize) {
        return getMessagesPaginated(pageNumber - 1, pageSize).getContent();
    }

    public Optional<Message> buscar(Integer id) {
        return repository.findById(id);
    }

    public String actualizar(Message message, Integer id) {
        Optional<Message> existing = repository.findById(id);
        if (existing.isEmpty()) {
            return "Could not find message with id: " + id;
        }
        Message value = existing.get();
        value.setMessageType(message.getMessageType());
        value.setSentDate(message.getSentDate());
        value.setSubject(message.getSubject());
        value.setContent(message.getContent());
        value.setStatus(message.getStatus());
        repository.save(value);
        return "Updated message with id: " + id;
    }

    public String eliminar(Integer id) {
        if (!repository.existsById(id)) {
            return "Could not find message with id: " + id;
        }
        repository.deleteById(id);
        return "Deleted message with id: " + id;
    }

    public Integer getTotalElements() {
        return Math.toIntExact(repository.count());
    }

    public Page<Message> getMessagesPaginated(int pageNumber, int pageSize) {
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        return repository.findAll(pageable);
    }
}
