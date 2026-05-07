package org.example.hospitalizationservice.repository;

import org.example.hospitalizationservice.entity.Ward;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WardRepository extends JpaRepository<Ward, Long> {
    List<Ward> findByDepartmentId(Long departmentId);
    boolean existsByDepartmentId(Long departmentId);
}