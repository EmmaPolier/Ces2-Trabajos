package com.emma.fithdelivery.repositories;

import com.emma.fithdelivery.models.Message;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MessageRepository extends JpaRepository<Message, Integer> {
}
