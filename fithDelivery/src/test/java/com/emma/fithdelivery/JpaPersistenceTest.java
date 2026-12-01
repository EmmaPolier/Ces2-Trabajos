package com.emma.fithdelivery;

import com.emma.fithdelivery.models.AssignmentStatus;
import com.emma.fithdelivery.models.AssignmentType;
import com.emma.fithdelivery.models.Attachment;
import com.emma.fithdelivery.models.AttachmentType;
import com.emma.fithdelivery.models.Message;
import com.emma.fithdelivery.models.MessageDetail;
import com.emma.fithdelivery.models.MessageStatus;
import com.emma.fithdelivery.models.MessageTag;
import com.emma.fithdelivery.models.MessageType;
import com.emma.fithdelivery.models.PriorityType;
import com.emma.fithdelivery.models.Tag;
import com.emma.fithdelivery.models.TagType;
import com.emma.fithdelivery.services.AttachmentService;
import com.emma.fithdelivery.services.MessageDetailService;
import com.emma.fithdelivery.services.MessageService;
import com.emma.fithdelivery.services.MessageTagService;
import com.emma.fithdelivery.services.TagService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class JpaPersistenceTest {
    @Autowired private MessageService messageService;
    @Autowired private MessageDetailService detailService;
    @Autowired private AttachmentService attachmentService;
    @Autowired private TagService tagService;
    @Autowired private MessageTagService messageTagService;

    @Test
    void persistsEntitiesAndReadsRelationshipDetails() {
        LocalDate today = LocalDate.now();

        Message message = new Message(MessageType.TEXT, today, "JPA test message", "Test content", MessageStatus.SENT);
        int messageId = messageService.crear(message);
        assertTrue(messageId > 0);
        assertEquals(MessageType.TEXT, messageService.buscar(messageId).orElseThrow().getMessageType());

        MessageDetail detail = new MessageDetail(
                messageId, PriorityType.HIGH, null, "01234567890123456789012345678901", true);
        int detailId = detailService.crear(detail);
        assertEquals(detailId, detailService.buscarPorMensajeId(messageId).orElseThrow().getMessageDetailId());

        Attachment attachment = new Attachment(
                messageId, AttachmentType.PDF, today, "jpa-test.pdf", new BigDecimal("12.50"));
        int attachmentId = attachmentService.crear(attachment);
        assertEquals(1, attachmentService.getTotalByMessageId(messageId));
        assertTrue(attachmentService.buscarPorMensajeIdYId(messageId, attachmentId).isPresent());

        Tag tag = new Tag(TagType.TOPIC, today, "JPA test", "#315C99");
        int tagId = tagService.crear(tag);
        MessageTag assignment = new MessageTag(
                messageId, tagId, AssignmentType.MANUAL, today, AssignmentStatus.ACTIVE);
        int assignmentId = messageTagService.crear(assignment);

        MessageTag found = messageTagService.buscarPorMensajeIdYTagId(messageId, tagId).orElseThrow();
        assertEquals(assignmentId, found.getMessageTagId());
        assertEquals(message.getSubject(), found.getMessageSubject());
        assertEquals(tag.getTagName(), found.getTagName());

        messageTagService.eliminar(assignmentId);
        attachmentService.eliminar(attachmentId);
        detailService.eliminar(detailId);
        tagService.eliminar(tagId);
        messageService.eliminar(messageId);
    }
}
