package com.vagnerhuzalo.goldenraspberry.api.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vagnerhuzalo.goldenraspberry.api.domain.Movie;
import com.vagnerhuzalo.goldenraspberry.api.domain.Producer;
import com.vagnerhuzalo.goldenraspberry.api.dto.ProducerIntervalItemResponse;
import com.vagnerhuzalo.goldenraspberry.api.dto.ProducerIntervalResponse;
import com.vagnerhuzalo.goldenraspberry.api.repository.MovieRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProducerAwardIntervalService {

    private final MovieRepository movieRepository;

    @Transactional(readOnly = true)
    public ProducerIntervalResponse getProducerAwardIntervals() {
        List<ProducerIntervalItemResponse> intervals = buildIntervals();
        if (intervals.isEmpty()) {
            return new ProducerIntervalResponse(List.of(), List.of());
        }

        int min = intervals.get(0).interval();
        int max = intervals.get(intervals.size() - 1).interval();

        return new ProducerIntervalResponse(
            intervals.stream().filter(item -> item.interval() == min).toList(),
            intervals.stream().filter(item -> item.interval() == max).toList()
        );
    }

    private List<ProducerIntervalItemResponse> buildIntervals() {
        Map<String, List<Integer>> winsByProducer = new HashMap<>();

        for (Movie movie : movieRepository.findByWinnerTrueOrderByReleaseYearAsc()) {
            for (Producer producer : movie.getProducers()) {
                winsByProducer.computeIfAbsent(producer.getName(), key -> new ArrayList<>())
                    .add(movie.getReleaseYear());
            }
        }

        return winsByProducer.entrySet().stream()
            .flatMap(entry -> toIntervals(entry.getKey(), entry.getValue()).stream())
            .sorted(Comparator.comparingInt(ProducerIntervalItemResponse::interval)
                .thenComparing(ProducerIntervalItemResponse::producer)
                .thenComparingInt(ProducerIntervalItemResponse::previousWin))
            .toList();
    }

    private List<ProducerIntervalItemResponse> toIntervals(String producer, List<Integer> wins) {
        List<ProducerIntervalItemResponse> intervals = new ArrayList<>();
        for (int i = 1; i < wins.size(); i++) {
            int previous = wins.get(i - 1);
            int current = wins.get(i);
            intervals.add(new ProducerIntervalItemResponse(producer, current - previous, previous, current));
        }
        return intervals;
    }
}
