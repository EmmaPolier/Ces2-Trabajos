package com.emma.fithdelivery.services;

import com.emma.fithdelivery.models.MessageDetail;
import com.emma.fithdelivery.repositories.MessageDetailRepository;
import com.emma.fithdelivery.repositories.DAO;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.List;

@Service
public class MessageDetailService implements DAO<MessageDetail> {
    private final MessageDetailRepository repository;

    public MessageDetailService(MessageDetailRepository repository) {
        this.repository = repository;
    }

    public Integer crear(MessageDetail detail) {
        return repository.save(detail).getMessageDetailId();
    }

    public Optional<MessageDetail> buscar(Integer id) {
        return repository.findById(id);
    }

    public Optional<MessageDetail> buscarPorMensajeId(Integer messageId) {
        return repository.findByMessageId(messageId);
    }

    public String actualizar(MessageDetail detail, Integer id) {
        Optional<MessageDetail> existing = repository.findById(id);
        if (existing.isEmpty()) {
            return "Could not find message detail with id: " + id;
        }
        MessageDetail value = existing.get();
        value.setPriorityType(detail.getPriorityType());
        value.setReadDate(detail.getReadDate());
        value.setContentHash(detail.getContentHash());
        value.setIsEncrypted(detail.getIsEncrypted());
        repository.save(value);
        return "Updated message detail with id: " + id;
    }

    public String eliminar(Integer id) {
        if (!repository.existsById(id)) {
            return "Could not find message detail with id: " + id;
        }
        repository.deleteById(id);
        return "Deleted message detail with id: " + id;
    }

    @Override
    public List<MessageDetail> list() {
        return repository.findAll();
    }

    @Override
    public Integer getTotalElements() {
        return Math.toIntExact(repository.count());
    }

    @Override
    public List<MessageDetail> myPagination(int pageNumber, int pageSize) {
        return repository.findAll(org.springframework.data.domain.PageRequest.of(
                Math.max(pageNumber - 1, 0), pageSize)).getContent();
    }
}
