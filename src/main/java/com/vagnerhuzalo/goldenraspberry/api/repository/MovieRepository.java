package com.vagnerhuzalo.goldenraspberry.api.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.vagnerhuzalo.goldenraspberry.api.domain.Movie;

import java.util.List;

public interface MovieRepository extends JpaRepository<Movie, Long> {

    @EntityGraph(attributePaths = "producers")
    List<Movie> findByWinnerTrueOrderByReleaseYearAsc();
}
