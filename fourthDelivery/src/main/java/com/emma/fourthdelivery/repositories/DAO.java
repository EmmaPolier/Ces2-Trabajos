package com.emma.fourthdelivery.repositories;

import java.util.List;
import java.util.Optional;

public interface DAO<T> {
    List<T> list();
    Integer crear(T entity);
    Optional<T> buscar(Integer id);
    String actualizar(T entity, Integer id);
    String eliminar(Integer id);
    Integer getTotalElements();
    List<T> myPagination(int pageNumber, int pageSize);
}