package com.emma.fithdelivery.repositories;

import com.emma.fithdelivery.models.MessageTag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface MessageTagRepository extends JpaRepository<MessageTag, Integer> {
    @Query("SELECT mt FROM MessageTag mt JOIN FETCH mt.message JOIN FETCH mt.tag " +
            "WHERE mt.messageId = :messageId AND mt.tagId = :tagId")
    Optional<MessageTag> findByMessageIdAndTagId(@Param("messageId") Integer messageId,
                                                  @Param("tagId") Integer tagId);
    Integer countByMessageId(Integer messageId);
    Integer countByTagId(Integer tagId);
    Page<MessageTag> findByMessageIdOrderByMessageTagIdDesc(Integer messageId, Pageable pageable);
    Page<MessageTag> findByTagIdOrderByMessageTagIdDesc(Integer tagId, Pageable pageable);
}
