package com.emma.fourthdelivery.repositories;

import com.emma.fourthdelivery.models.MessageDetail;
import com.emma.fourthdelivery.models.PriorityType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Types;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Repository
public class MessageDetailRepository implements DAO<MessageDetail> {

    private final JdbcTemplate jdbcTemplate;

    public MessageDetailRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private String toDbPriorityType(PriorityType priority) {
        return switch (priority) {
            case LOW -> "BAJA";
            case MEDIUM -> "MEDIA";
            case HIGH -> "ALTA";
            case URGENT -> "URGENTE";
            case CRITICAL -> "CRITICA";
        };
    }

    private PriorityType fromDbPriorityType(String dbValue) {
        return switch (dbValue) {
            case "BAJA" -> PriorityType.LOW;
            case "MEDIA" -> PriorityType.MEDIUM;
            case "ALTA" -> PriorityType.HIGH;
            case "URGENTE" -> PriorityType.URGENT;
            case "CRITICA" -> PriorityType.CRITICAL;
            default -> throw new IllegalArgumentException("Unknown priority type: " + dbValue);
        };
    }

    private final RowMapper<MessageDetail> rowMapper = (rs, rowNum) -> {
        MessageDetail detail = new MessageDetail();
        detail.setMessageDetailId(rs.getInt("id_detalle_mensaje"));
        detail.setMessageId(rs.getInt("id_mensaje"));
        detail.setPriorityType(fromDbPriorityType(rs.getString("tipo_prioridad")));
        Date readDate = rs.getDate("fecha_lectura");
        detail.setReadDate(readDate != null ? readDate.toLocalDate() : null);
        detail.setContentHash(rs.getString("hash_contenido"));
        detail.setIsEncrypted(rs.getBoolean("es_cifrado"));
        return detail;
    };

    @Override
    public List<MessageDetail> list() {
        String sql = "SELECT id_detalle_mensaje, id_mensaje, tipo_prioridad, fecha_lectura, hash_contenido, es_cifrado FROM detalle";
        return jdbcTemplate.query(sql, rowMapper);
    }

    @Override
    public Integer crear(MessageDetail detail) {
        String sql = "INSERT INTO detalle (id_mensaje, tipo_prioridad, fecha_lectura, hash_contenido, es_cifrado) VALUES (?, ?, ?, ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, detail.getMessageId());
            ps.setString(2, toDbPriorityType(detail.getPriorityType()));
            if (detail.getReadDate() != null) {
                ps.setDate(3, Date.valueOf(detail.getReadDate()));
            } else {
                ps.setNull(3, Types.DATE);
            }
            ps.setString(4, detail.getContentHash());
            ps.setBoolean(5, Boolean.TRUE.equals(detail.getIsEncrypted()));
            return ps;
        }, keyHolder);

        return Objects.requireNonNull(keyHolder.getKey()).intValue();
    }

    @Override
    public Optional<MessageDetail> buscar(Integer id) {
        String sql = "SELECT id_detalle_mensaje, id_mensaje, tipo_prioridad, fecha_lectura, hash_contenido, es_cifrado FROM detalle WHERE id_detalle_mensaje = ?";
        return jdbcTemplate.query(sql, rowMapper, id)
                .stream()
                .findFirst();
    }

    @Override
    public String actualizar(MessageDetail detail, Integer id) {
        String sql = "UPDATE detalle SET tipo_prioridad = ?, fecha_lectura = ?, hash_contenido = ?, es_cifrado = ? WHERE id_detalle_mensaje = ?";
        int updated = jdbcTemplate.update(
                sql,
                toDbPriorityType(detail.getPriorityType()),
                detail.getReadDate() != null ? Date.valueOf(detail.getReadDate()) : null,
                detail.getContentHash(),
                Boolean.TRUE.equals(detail.getIsEncrypted()),
                id
        );
        return updated == 1
                ? "Message detail updated with id: " + id
                : "Could not update message detail with id: " + id;
    }

    @Override
    public String eliminar(Integer id) {
        String sql = "DELETE FROM detalle WHERE id_detalle_mensaje = ?";
        int deleted = jdbcTemplate.update(sql, id);
        return deleted == 1
                ? "Deleted message detail with id: " + id
                : "Could not delete message detail with id: " + id;
    }

    @Override
    public Integer getTotalElements() {
        String sql = "SELECT COUNT(*) FROM detalle";
        return jdbcTemplate.queryForObject(sql, Integer.class);
    }

    // One-to-one relationship: pagination is not needed since there is only one detail per message
    @Override
    public List<MessageDetail> myPagination(int pageNumber, int pageSize) {
        return List.of();
    }

    // One-to-one relationship: look up the detail by the message's primary key
    public Optional<MessageDetail> findByMessageId(Integer messageId) {
        String sql = "SELECT id_detalle_mensaje, id_mensaje, tipo_prioridad, fecha_lectura, hash_contenido, es_cifrado FROM detalle WHERE id_mensaje = ?";
        return jdbcTemplate.query(sql, rowMapper, messageId)
                .stream()
                .findFirst();
    }
}