package com.emma.fithdelivery.services;

import com.emma.fithdelivery.models.Attachment;
import com.emma.fithdelivery.repositories.AttachmentRepository;
import com.emma.fithdelivery.repositories.DAO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.List;

@Service
public class AttachmentService implements DAO<Attachment> {
    private final AttachmentRepository repository;

    public AttachmentService(AttachmentRepository repository) {
        this.repository = repository;
    }

    public Integer crear(Attachment attachment) {
        return repository.save(attachment).getAttachmentId();
    }

    public Optional<Attachment> buscar(Integer id) {
        return repository.findById(id);
    }

    public Optional<Attachment> buscarPorMensajeIdYId(Integer messageId, Integer id) {
        return repository.findByMessageIdAndAttachmentId(messageId, id);
    }

    public String actualizar(Attachment attachment, Integer id) {
        Optional<Attachment> existing = repository.findById(id);
        if (existing.isEmpty()) {
            return "Could not find attachment with id: " + id;
        }
        Attachment value = existing.get();
        value.setAttachmentType(attachment.getAttachmentType());
        value.setAttachmentDate(attachment.getAttachmentDate());
        value.setFileName(attachment.getFileName());
        value.setSizeKb(attachment.getSizeKb());
        repository.save(value);
        return "Updated attachment with id: " + id;
    }

    public String eliminar(Integer id) {
        if (!repository.existsById(id)) {
            return "Could not find attachment with id: " + id;
        }
        repository.deleteById(id);
        return "Deleted attachment with id: " + id;
    }

    public Integer getTotalByMessageId(Integer messageId) {
        return repository.countByMessageId(messageId);
    }

    public Page<Attachment> paginateByMessageId(Integer messageId, int pageNumber, int pageSize) {
        return repository.findByMessageIdOrderByAttachmentIdDesc(
                messageId, PageRequest.of(pageNumber, pageSize));
    }

    public boolean existsFileName(Integer messageId, String fileName) {
        return repository.existsByMessageIdAndFileName(messageId, fileName);
    }

    @Override
    public List<Attachment> list() {
        return repository.findAll();
    }

    @Override
    public Integer getTotalElements() {
        return Math.toIntExact(repository.count());
    }

    @Override
    public List<Attachment> myPagination(int pageNumber, int pageSize) {
        return repository.findAll(org.springframework.data.domain.PageRequest.of(
                Math.max(pageNumber - 1, 0), pageSize)).getContent();
    }
}
