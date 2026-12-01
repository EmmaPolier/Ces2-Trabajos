package com.emma.fourthdelivery.repositories;

import com.emma.fourthdelivery.models.AssignmentStatus;
import com.emma.fourthdelivery.models.AssignmentType;
import com.emma.fourthdelivery.models.MessageTag;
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

// Join table for the many-to-many relationship between mensaje and etiqueta
@Repository
public class MessageTagRepository implements DAO<MessageTag> {

    private final JdbcTemplate jdbcTemplate;

    public MessageTagRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private String toDbAssignmentType(AssignmentType type) {
        return switch (type) {
            case AUTOMATIC -> "AUTOMATICA";
            case MANUAL -> "MANUAL";
            case SUGGESTED -> "SUGERIDA";
            case IMPORTED -> "IMPORTADA";
        };
    }

    private AssignmentType fromDbAssignmentType(String dbValue) {
        return switch (dbValue) {
            case "AUTOMATICA" -> AssignmentType.AUTOMATIC;
            case "MANUAL" -> AssignmentType.MANUAL;
            case "SUGERIDA" -> AssignmentType.SUGGESTED;
            case "IMPORTADA" -> AssignmentType.IMPORTED;
            default -> throw new IllegalArgumentException("Unknown assignment type: " + dbValue);
        };
    }

    private String toDbAssignmentStatus(AssignmentStatus status) {
        return switch (status) {
            case ACTIVE -> "ACTIVA";
            case INACTIVE -> "INACTIVA";
            case PENDING -> "PENDIENTE";
        };
    }

    private AssignmentStatus fromDbAssignmentStatus(String dbValue) {
        return switch (dbValue) {
            case "ACTIVA" -> AssignmentStatus.ACTIVE;
            case "INACTIVA" -> AssignmentStatus.INACTIVE;
            case "PENDIENTE" -> AssignmentStatus.PENDING;
            default -> throw new IllegalArgumentException("Unknown assignment status: " + dbValue);
        };
    }

    // Maps rows from mensaje_etiqueta without JOIN
    private final RowMapper<MessageTag> rowMapper = (rs, rowNum) -> {
        MessageTag mt = new MessageTag();
        mt.setMessageTagId(rs.getInt("id_mensaje_etiqueta"));
        mt.setMessageId(rs.getInt("id_mensaje"));
        mt.setTagId(rs.getInt("id_etiqueta"));
        mt.setAssignmentType(fromDbAssignmentType(rs.getString("tipo_asignacion")));
        Date assignmentDate = rs.getDate("fecha_asignacion");
        mt.setAssignmentDate(assignmentDate != null ? assignmentDate.toLocalDate() : null);
        mt.setStatus(fromDbAssignmentStatus(rs.getString("estado")));
        return mt;
    };

    // Maps rows from JOIN queries: also brings message subject and tag name
    private final RowMapper<MessageTag> rowMapperJoin = (rs, rowNum) -> {
        MessageTag mt = new MessageTag();
        mt.setMessageTagId(rs.getInt("id_mensaje_etiqueta"));
        mt.setMessageId(rs.getInt("id_mensaje"));
        mt.setTagId(rs.getInt("id_etiqueta"));
        mt.setAssignmentType(fromDbAssignmentType(rs.getString("tipo_asignacion")));
        Date assignmentDate = rs.getDate("fecha_asignacion");
        mt.setAssignmentDate(assignmentDate != null ? assignmentDate.toLocalDate() : null);
        mt.setStatus(fromDbAssignmentStatus(rs.getString("estado")));
        mt.setMessageSubject(rs.getString("asunto"));
        mt.setTagName(rs.getString("nombre_etiqueta"));
        return mt;
    };

    private static final String SELECT_JOIN = """
            SELECT mt.id_mensaje_etiqueta, mt.id_mensaje, mt.id_etiqueta, mt.tipo_asignacion,
                   mt.fecha_asignacion, mt.estado, m.asunto, e.nombre_etiqueta
            FROM mensaje_etiqueta mt
            JOIN mensaje m ON m.id_mensaje = mt.id_mensaje
            JOIN etiqueta e ON e.id_etiqueta = mt.id_etiqueta
            """;

    @Override
    public List<MessageTag> list() {
        String sql = "SELECT id_mensaje_etiqueta, id_mensaje, id_etiqueta, tipo_asignacion, fecha_asignacion, estado FROM mensaje_etiqueta";
        return jdbcTemplate.query(sql, rowMapper);
    }

    @Override
    public Integer crear(MessageTag mt) {
        String sql = "INSERT INTO mensaje_etiqueta (id_mensaje, id_etiqueta, tipo_asignacion, fecha_asignacion, estado) VALUES (?, ?, ?, ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, mt.getMessageId());
            ps.setInt(2, mt.getTagId());
            ps.setString(3, toDbAssignmentType(mt.getAssignmentType()));
            ps.setDate(4, mt.getAssignmentDate() != null ? Date.valueOf(mt.getAssignmentDate()) : null);
            ps.setString(5, toDbAssignmentStatus(mt.getStatus()));
            return ps;
        }, keyHolder);

        return Objects.requireNonNull(keyHolder.getKey()).intValue();
    }

    @Override
    public Optional<MessageTag> buscar(Integer id) {
        String sql = "SELECT id_mensaje_etiqueta, id_mensaje, id_etiqueta, tipo_asignacion, fecha_asignacion, estado FROM mensaje_etiqueta WHERE id_mensaje_etiqueta = ?";
        return jdbcTemplate.query(sql, rowMapper, id)
                .stream()
                .findFirst();
    }

    // Only relationship attributes are updated; message and tag foreign keys do not change
    @Override
    public String actualizar(MessageTag mt, Integer id) {
        String sql = "UPDATE mensaje_etiqueta SET tipo_asignacion = ?, fecha_asignacion = ?, estado = ? WHERE id_mensaje_etiqueta = ?";
        int updated = jdbcTemplate.update(
                sql,
                toDbAssignmentType(mt.getAssignmentType()),
                mt.getAssignmentDate() != null ? Date.valueOf(mt.getAssignmentDate()) : null,
                toDbAssignmentStatus(mt.getStatus()),
                id
        );
        return updated == 1
                ? "Message-tag relationship updated with id: " + id
                : "Could not update message-tag relationship with id: " + id;
    }

    @Override
    public String eliminar(Integer id) {
        String sql = "DELETE FROM mensaje_etiqueta WHERE id_mensaje_etiqueta = ?";
        int deleted = jdbcTemplate.update(sql, id);
        return deleted == 1
                ? "Deleted message-tag relationship with id: " + id
                : "Could not delete message-tag relationship with id: " + id;
    }

    @Override
    public Integer getTotalElements() {
        String sql = "SELECT COUNT(*) FROM mensaje_etiqueta";
        return jdbcTemplate.queryForObject(sql, Integer.class);
    }

    @Override
    public List<MessageTag> myPagination(int pageNumber, int pageSize) {
        int offset = 0;
        if (pageNumber > 1) {
            offset = (pageNumber - 1) * pageSize;
        }
        String sql = SELECT_JOIN + " ORDER BY mt.id_mensaje_etiqueta DESC LIMIT ? OFFSET ?";
        return jdbcTemplate.query(sql, rowMapperJoin, pageSize, offset);
    }

    // Finds the relationship between a message and a tag using both foreign keys
    public Optional<MessageTag> findByMessageIdAndTagId(int messageId, int tagId) {
        String sql = SELECT_JOIN + " WHERE mt.id_mensaje = ? AND mt.id_etiqueta = ?";
        return jdbcTemplate.query(sql, rowMapperJoin, messageId, tagId)
                .stream()
                .findFirst();
    }

    // Counts how many tags a message has
    public int getTotalByMessageId(int messageId) {
        String sql = "SELECT COUNT(*) FROM mensaje_etiqueta WHERE id_mensaje = ?";
        Integer total = jdbcTemplate.queryForObject(sql, Integer.class, messageId);
        return Optional.ofNullable(total).orElse(0);
    }

    // All tags for a message, paginated
    public List<MessageTag> paginateByMessageId(int messageId, int pageNumber, int pageSize) {
        int offset = 0;
        if (pageNumber > 1) {
            offset = (pageNumber - 1) * pageSize;
        }
        String sql = SELECT_JOIN + " WHERE mt.id_mensaje = ? ORDER BY mt.id_mensaje_etiqueta DESC LIMIT ? OFFSET ?";
        return jdbcTemplate.query(sql, rowMapperJoin, messageId, pageSize, offset);
    }

    // Counts how many messages have a tag
    public int getTotalByTagId(int tagId) {
        String sql = "SELECT COUNT(*) FROM mensaje_etiqueta WHERE id_etiqueta = ?";
        Integer total = jdbcTemplate.queryForObject(sql, Integer.class, tagId);
        return Optional.ofNullable(total).orElse(0);
    }

    // All messages for a tag, paginated
    public List<MessageTag> paginateByTagId(int tagId, int pageNumber, int pageSize) {
        int offset = 0;
        if (pageNumber > 1) {
            offset = (pageNumber - 1) * pageSize;
        }
        String sql = SELECT_JOIN + " WHERE mt.id_etiqueta = ? ORDER BY mt.id_mensaje_etiqueta DESC LIMIT ? OFFSET ?";
        return jdbcTemplate.query(sql, rowMapperJoin, tagId, pageSize, offset);
    }
}