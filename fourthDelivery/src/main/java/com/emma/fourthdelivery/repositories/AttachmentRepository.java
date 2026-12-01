package com.emma.fourthdelivery.repositories;

import com.emma.fourthdelivery.models.Attachment;
import com.emma.fourthdelivery.models.AttachmentType;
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
public class AttachmentRepository implements DAO<Attachment> {

    private final JdbcTemplate jdbcTemplate;

    public AttachmentRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private String toDbAttachmentType(AttachmentType type) {
        return switch (type) {
            case IMAGE -> "IMAGEN";
            case VIDEO -> "VIDEO";
            case AUDIO -> "AUDIO";
            case PDF -> "PDF";
            case DOCUMENT -> "DOCUMENTO";
            case ARCHIVE -> "COMPRIMIDO";
        };
    }

    private AttachmentType fromDbAttachmentType(String dbValue) {
        return switch (dbValue) {
            case "IMAGEN" -> AttachmentType.IMAGE;
            case "VIDEO" -> AttachmentType.VIDEO;
            case "AUDIO" -> AttachmentType.AUDIO;
            case "PDF" -> AttachmentType.PDF;
            case "DOCUMENTO" -> AttachmentType.DOCUMENT;
            case "COMPRIMIDO" -> AttachmentType.ARCHIVE;
            default -> throw new IllegalArgumentException("Unknown attachment type: " + dbValue);
        };
    }

    private final RowMapper<Attachment> rowMapper = (rs, rowNum) -> {
        Attachment attachment = new Attachment();
        attachment.setAttachmentId(rs.getInt("id_adjunto"));
        attachment.setMessageId(rs.getInt("id_mensaje"));
        attachment.setAttachmentType(fromDbAttachmentType(rs.getString("tipo_adjunto")));
        Date attachmentDate = rs.getDate("fecha_adjuncion");
        attachment.setAttachmentDate(attachmentDate != null ? attachmentDate.toLocalDate() : null);
        attachment.setFileName(rs.getString("nombre_archivo"));
        attachment.setSizeKb(rs.getBigDecimal("tamano_kb"));
        return attachment;
    };

    @Override
    public List<Attachment> list() {
        String sql = "SELECT id_adjunto, id_mensaje, tipo_adjunto, fecha_adjuncion, nombre_archivo, tamano_kb FROM mensajeadjunto";
        return jdbcTemplate.query(sql, rowMapper);
    }

    @Override
    public Integer crear(Attachment attachment) {
        String sql = "INSERT INTO mensajeadjunto (id_mensaje, tipo_adjunto, fecha_adjuncion, nombre_archivo, tamano_kb) VALUES (?, ?, ?, ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, attachment.getMessageId());
            ps.setString(2, toDbAttachmentType(attachment.getAttachmentType()));
            ps.setDate(3, attachment.getAttachmentDate() != null ? Date.valueOf(attachment.getAttachmentDate()) : null);
            ps.setString(4, attachment.getFileName());
            ps.setBigDecimal(5, attachment.getSizeKb());
            return ps;
        }, keyHolder);

        return Objects.requireNonNull(keyHolder.getKey()).intValue();
    }

    @Override
    public Optional<Attachment> buscar(Integer id) {
        String sql = "SELECT id_adjunto, id_mensaje, tipo_adjunto, fecha_adjuncion, nombre_archivo, tamano_kb FROM mensajeadjunto WHERE id_adjunto = ?";
        return jdbcTemplate.query(sql, rowMapper, id)
                .stream()
                .findFirst();
    }

    // Finds an attachment by primary key only if it belongs to the given message
    public Optional<Attachment> findByMessageIdAndId(Integer messageId, Integer id) {
        String sql = "SELECT id_adjunto, id_mensaje, tipo_adjunto, fecha_adjuncion, nombre_archivo, tamano_kb FROM mensajeadjunto WHERE id_adjunto = ? AND id_mensaje = ?";
        return jdbcTemplate.query(sql, rowMapper, id, messageId)
                .stream()
                .findFirst();
    }

    @Override
    public String actualizar(Attachment attachment, Integer id) {
        String sql = "UPDATE mensajeadjunto SET tipo_adjunto = ?, fecha_adjuncion = ?, nombre_archivo = ?, tamano_kb = ? WHERE id_adjunto = ?";
        int updated = jdbcTemplate.update(
                sql,
                toDbAttachmentType(attachment.getAttachmentType()),
                attachment.getAttachmentDate() != null ? Date.valueOf(attachment.getAttachmentDate()) : null,
                attachment.getFileName(),
                attachment.getSizeKb(),
                id
        );
        return updated == 1
                ? "Attachment updated with id: " + id
                : "Could not update attachment with id: " + id;
    }

    @Override
    public String eliminar(Integer id) {
        String sql = "DELETE FROM mensajeadjunto WHERE id_adjunto = ?";
        int deleted = jdbcTemplate.update(sql, id);
        return deleted == 1
                ? "Deleted attachment with id: " + id
                : "Could not delete attachment with id: " + id;
    }

    @Override
    public Integer getTotalElements() {
        String sql = "SELECT COUNT(*) FROM mensajeadjunto";
        return jdbcTemplate.queryForObject(sql, Integer.class);
    }

    @Override
    public List<Attachment> myPagination(int pageNumber, int pageSize) {
        int offset = 0;
        if (pageNumber > 1) {
            offset = (pageNumber - 1) * pageSize;
        }
        String sql = "SELECT id_adjunto, id_mensaje, tipo_adjunto, fecha_adjuncion, nombre_archivo, tamano_kb FROM mensajeadjunto ORDER BY id_adjunto DESC LIMIT ? OFFSET ?";
        return jdbcTemplate.query(sql, rowMapper, pageSize, offset);
    }

    // How many attachments a message has (one-to-many relationship)
    public Integer getTotalByMessageId(int messageId) {
        String sql = "SELECT COUNT(*) FROM mensajeadjunto WHERE id_mensaje = ?";
        return jdbcTemplate.queryForObject(sql, Integer.class, messageId);
    }

    // All attachments for a message, paginated
    public List<Attachment> paginateByMessageId(int messageId, int pageNumber, int pageSize) {
        int offset = 0;
        if (pageNumber > 1) {
            offset = (pageNumber - 1) * pageSize;
        }
        String sql = "SELECT id_adjunto, id_mensaje, tipo_adjunto, fecha_adjuncion, nombre_archivo, tamano_kb FROM mensajeadjunto WHERE id_mensaje = ? ORDER BY id_adjunto DESC LIMIT ? OFFSET ?";
        return jdbcTemplate.query(sql, rowMapper, messageId, pageSize, offset);
    }

    // True if the message already has an attachment with that file name (ignores excludeId when editing)
    public boolean existsFileName(int messageId, String fileName, int excludeId) {
        String sql = "SELECT COUNT(*) FROM mensajeadjunto WHERE id_mensaje = ? AND nombre_archivo = ? AND id_adjunto <> ?";
        Integer total = jdbcTemplate.queryForObject(sql, Integer.class, messageId, fileName, excludeId);
        return total != null && total > 0;
    }
}