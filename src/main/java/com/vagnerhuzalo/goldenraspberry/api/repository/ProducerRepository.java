package com.vagnerhuzalo.goldenraspberry.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vagnerhuzalo.goldenraspberry.api.domain.Producer;

import java.util.Optional;

public interface ProducerRepository extends JpaRepository<Producer, Long> {

    Optional<Producer> findByName(String name);
}
