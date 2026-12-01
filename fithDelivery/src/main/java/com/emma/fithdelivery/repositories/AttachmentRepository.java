package com.emma.fithdelivery.repositories;

import com.emma.fithdelivery.models.Attachment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AttachmentRepository extends JpaRepository<Attachment, Integer> {
    Optional<Attachment> findByMessageIdAndAttachmentId(Integer messageId, Integer attachmentId);
    Integer countByMessageId(Integer messageId);
    Page<Attachment> findByMessageIdOrderByAttachmentIdDesc(Integer messageId, Pageable pageable);
    boolean existsByMessageIdAndFileName(Integer messageId, String fileName);
}
