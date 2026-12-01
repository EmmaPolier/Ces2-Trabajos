package com.emma.fithdelivery.repositories;

import com.emma.fithdelivery.models.MessageTag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MessageTagRepository extends JpaRepository<MessageTag, Integer> {
    Optional<MessageTag> findByMessageIdAndTagId(Integer messageId, Integer tagId);
    Integer countByMessageId(Integer messageId);
    Integer countByTagId(Integer tagId);
    Page<MessageTag> findByMessageIdOrderByMessageTagIdDesc(Integer messageId, Pageable pageable);
    Page<MessageTag> findByTagIdOrderByMessageTagIdDesc(Integer tagId, Pageable pageable);
}
