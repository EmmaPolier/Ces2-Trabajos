package com.emma.fourthdelivery.repositories;

import com.emma.fourthdelivery.models.Tag;
import com.emma.fourthdelivery.models.TagType;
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
public class TagRepository implements DAO<Tag> {

    private final JdbcTemplate jdbcTemplate;

    public TagRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private String toDbTagType(TagType type) {
        return switch (type) {
            case CATEGORY -> "CATEGORIA";
            case PRIORITY -> "PRIORIDAD";
            case TOPIC -> "TEMA";
            case PROJECT -> "PROYECTO";
            case DEPARTMENT -> "DEPARTAMENTO";
        };
    }

    private TagType fromDbTagType(String dbValue) {
        return switch (dbValue) {
            case "CATEGORIA" -> TagType.CATEGORY;
            case "PRIORIDAD" -> TagType.PRIORITY;
            case "TEMA" -> TagType.TOPIC;
            case "PROYECTO" -> TagType.PROJECT;
            case "DEPARTAMENTO" -> TagType.DEPARTMENT;
            default -> throw new IllegalArgumentException("Unknown tag type: " + dbValue);
        };
    }

    private final RowMapper<Tag> rowMapper = (rs, rowNum) -> {
        Tag tag = new Tag();
        tag.setTagId(rs.getInt("id_etiqueta"));
        tag.setTagType(fromDbTagType(rs.getString("tipo_etiqueta")));
        Date creationDate = rs.getDate("fecha_creacion");
        tag.setCreationDate(creationDate != null ? creationDate.toLocalDate() : null);
        tag.setTagName(rs.getString("nombre_etiqueta"));
        tag.setColor(rs.getString("color"));
        return tag;
    };

    @Override
    public List<Tag> list() {
        String sql = "SELECT id_etiqueta, tipo_etiqueta, fecha_creacion, nombre_etiqueta, color FROM etiqueta ORDER BY nombre_etiqueta";
        return jdbcTemplate.query(sql, rowMapper);
    }

    @Override
    public Integer crear(Tag tag) {
        String sql = "INSERT INTO etiqueta (tipo_etiqueta, fecha_creacion, nombre_etiqueta, color) VALUES (?, ?, ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, toDbTagType(tag.getTagType()));
            ps.setDate(2, tag.getCreationDate() != null ? Date.valueOf(tag.getCreationDate()) : null);
            ps.setString(3, tag.getTagName());
            ps.setString(4, tag.getColor());
            return ps;
        }, keyHolder);

        return Objects.requireNonNull(keyHolder.getKey()).intValue();
    }

    @Override
    public Optional<Tag> buscar(Integer id) {
        String sql = "SELECT id_etiqueta, tipo_etiqueta, fecha_creacion, nombre_etiqueta, color FROM etiqueta WHERE id_etiqueta = ?";
        return jdbcTemplate.query(sql, rowMapper, id)
                .stream()
                .findFirst();
    }

    @Override
    public String actualizar(Tag tag, Integer id) {
        String sql = "UPDATE etiqueta SET tipo_etiqueta = ?, fecha_creacion = ?, nombre_etiqueta = ?, color = ? WHERE id_etiqueta = ?";
        int updated = jdbcTemplate.update(
                sql,
                toDbTagType(tag.getTagType()),
                tag.getCreationDate() != null ? Date.valueOf(tag.getCreationDate()) : null,
                tag.getTagName(),
                tag.getColor(),
                id
        );
        return updated == 1
                ? "Tag updated with id: " + id
                : "Could not update tag with id: " + id;
    }

    @Override
    public String eliminar(Integer id) {
        String sql = "DELETE FROM etiqueta WHERE id_etiqueta = ?";
        int deleted = jdbcTemplate.update(sql, id);
        return deleted == 1
                ? "Deleted tag with id: " + id
                : "Could not delete tag with id: " + id;
    }

    @Override
    public Integer getTotalElements() {
        String sql = "SELECT COUNT(*) FROM etiqueta";
        return jdbcTemplate.queryForObject(sql, Integer.class);
    }

    @Override
    public List<Tag> myPagination(int pageNumber, int pageSize) {
        int offset = 0;
        if (pageNumber > 1) {
            offset = (pageNumber - 1) * pageSize;
        }
        String sql = "SELECT id_etiqueta, tipo_etiqueta, fecha_creacion, nombre_etiqueta, color FROM etiqueta ORDER BY id_etiqueta DESC LIMIT ? OFFSET ?";
        return jdbcTemplate.query(sql, rowMapper, pageSize, offset);
    }
}