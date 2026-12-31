package com.handoff.handoff.incident;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface IncidentRepository extends JpaRepository<Incident, Long> {

    @Override
    @EntityGraph(attributePaths = "assignee")   // load incidents AND their assignees in one JOIN query
    List<Incident> findAll();
}