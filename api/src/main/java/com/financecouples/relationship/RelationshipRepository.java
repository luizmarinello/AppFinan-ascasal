package com.financecouples.relationship;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RelationshipRepository extends JpaRepository<Relationship, UUID> {
}
