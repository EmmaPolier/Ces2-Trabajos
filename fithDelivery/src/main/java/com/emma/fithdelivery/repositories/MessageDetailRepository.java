package com.emma.fithdelivery.repositories;

import com.emma.fithdelivery.models.MessageDetail;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MessageDetailRepository extends JpaRepository<MessageDetail, Integer> {
    Optional<MessageDetail> findByMessageId(Integer messageId);
}
