package com.vagnerhuzalo.goldenraspberry.api.domain;

import java.util.LinkedHashSet;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "movies")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Movie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "release_year", nullable = false)
    private Integer releaseYear;

    @Column(name = "title", nullable = false, length = 255)
    private String title;

    @Column(name = "studios", nullable = false, length = 1000)
    private String studios;

    @Column(name = "winner", nullable = false)
    private boolean winner;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "movie_producers",
        joinColumns = @JoinColumn(name = "movie_id"),
        inverseJoinColumns = @JoinColumn(name = "producer_id")
    )
    private Set<Producer> producers = new LinkedHashSet<>();

    public Movie(Integer releaseYear, String title, String studios, boolean winner) {
        this.releaseYear = releaseYear;
        this.title = title;
        this.studios = studios;
        this.winner = winner;
    }

    public void addProducer(Producer producer) {
        producers.add(producer);
        producer.getMovies().add(this);
    }
}
