package com.emma.fourthdelivery.repositories;

import com.emma.fourthdelivery.models.Message;
import com.emma.fourthdelivery.models.MessageStatus;
import com.emma.fourthdelivery.models.MessageType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Repository
public class MessageRepository implements DAO<Message> {

    private final JdbcTemplate jdbcTemplate;

    public MessageRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private String toDbMessageType(MessageType type) {
        return switch (type) {
            case TEXT -> "TEXTO";
            case IMAGE -> "IMAGEN";
            case VIDEO -> "VIDEO";
            case AUDIO -> "AUDIO";
            case DOCUMENT -> "DOCUMENTO";
            case MIXED -> "MIXTO";
        };
    }

    private MessageType fromDbMessageType(String dbValue) {
        return switch (dbValue) {
            case "TEXTO" -> MessageType.TEXT;
            case "IMAGEN" -> MessageType.IMAGE;
            case "VIDEO" -> MessageType.VIDEO;
            case "AUDIO" -> MessageType.AUDIO;
            case "DOCUMENTO" -> MessageType.DOCUMENT;
            case "MIXTO" -> MessageType.MIXED;
            default -> throw new IllegalArgumentException("Unknown message type: " + dbValue);
        };
    }

    private String toDbMessageStatus(MessageStatus status) {
        return switch (status) {
            case SENT -> "ENVIADO";
            case RECEIVED -> "RECIBIDO";
            case READ -> "LEIDO";
            case ARCHIVED -> "ARCHIVADO";
        };
    }

    private MessageStatus fromDbMessageStatus(String dbValue) {
        return switch (dbValue) {
            case "ENVIADO" -> MessageStatus.SENT;
            case "RECIBIDO" -> MessageStatus.RECEIVED;
            case "LEIDO" -> MessageStatus.READ;
            case "ARCHIVADO" -> MessageStatus.ARCHIVED;
            default -> throw new IllegalArgumentException("Unknown message status: " + dbValue);
        };
    }

    private final RowMapper<Message> rowMapper = (rs, rowNum) -> {
        Message message = new Message();
        message.setMessageId(rs.getInt("id_mensaje"));
        message.setMessageType(fromDbMessageType(rs.getString("tipo_mensaje")));
        Date sentDate = rs.getDate("fecha_envio");
        message.setSentDate(sentDate != null ? sentDate.toLocalDate() : null);
        message.setSubject(rs.getString("asunto"));
        message.setContent(rs.getString("contenido"));
        message.setStatus(fromDbMessageStatus(rs.getString("estado")));
        return message;
    };

    @Override
    public List<Message> list() {
        String sql = "SELECT id_mensaje, tipo_mensaje, fecha_envio, asunto, contenido, estado FROM mensaje";
        return jdbcTemplate.query(sql, rowMapper);
    }

    @Override
    public Integer crear(Message message) {
        String sql = "INSERT INTO mensaje (tipo_mensaje, fecha_envio, asunto, contenido, estado) VALUES (?, ?, ?, ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, toDbMessageType(message.getMessageType()));
            ps.setDate(2, message.getSentDate() != null ? Date.valueOf(message.getSentDate()) : null);
            ps.setString(3, message.getSubject());
            ps.setString(4, message.getContent());
            ps.setString(5, toDbMessageStatus(message.getStatus()));
            return ps;
        }, keyHolder);

        return Objects.requireNonNull(keyHolder.getKey()).intValue();
    }

    @Override
    public Optional<Message> buscar(Integer id) {
        String sql = "SELECT id_mensaje, tipo_mensaje, fecha_envio, asunto, contenido, estado FROM mensaje WHERE id_mensaje = ?";
        return jdbcTemplate.query(sql, rowMapper, id)
                .stream()
                .findFirst();
    }

    @Override
    public String actualizar(Message message, Integer id) {
        String sql = "UPDATE mensaje SET tipo_mensaje = ?, fecha_envio = ?, asunto = ?, contenido = ?, estado = ? WHERE id_mensaje = ?";
        int updated = jdbcTemplate.update(
                sql,
                toDbMessageType(message.getMessageType()),
                message.getSentDate() != null ? Date.valueOf(message.getSentDate()) : null,
                message.getSubject(),
                message.getContent(),
                toDbMessageStatus(message.getStatus()),
                id
        );
        return updated == 1
                ? "Message updated with id: " + id
                : "Could not update message with id: " + id;
    }

    @Override
    public String eliminar(Integer id) {
        String sql = "DELETE FROM mensaje WHERE id_mensaje = ?";
        int deleted = jdbcTemplate.update(sql, id);
        return deleted == 1
                ? "Deleted message with id: " + id
                : "Could not delete message with id: " + id;
    }

    @Override
    public Integer getTotalElements() {
        String sql = "SELECT COUNT(*) FROM mensaje";
        return jdbcTemplate.queryForObject(sql, Integer.class);
    }

    @Override
    public List<Message> myPagination(int pageNumber, int pageSize) {
        int offset = 0;
        if (pageNumber > 1) {
            offset = (pageNumber - 1) * pageSize;
        }
        String sql = "SELECT id_mensaje, tipo_mensaje, fecha_envio, asunto, contenido, estado FROM mensaje ORDER BY id_mensaje DESC LIMIT ? OFFSET ?";
        return jdbcTemplate.query(sql, rowMapper, pageSize, offset);
    }
}