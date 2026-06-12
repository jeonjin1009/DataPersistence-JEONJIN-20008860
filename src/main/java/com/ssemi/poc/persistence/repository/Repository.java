package com.ssemi.poc.persistence.repository;

import java.util.List;
import java.util.Optional;

/**
 * 파일 기반 CRUD 공통 인터페이스.
 * 실제 시스템에서 Sample, Order 등 각 도메인 Repository가 이를 구현한다.
 */
public interface Repository<T, ID> {
    T save(T entity);
    List<T> findAll();
    Optional<T> findById(ID id);
    boolean update(T entity);
    boolean deleteById(ID id);
}
