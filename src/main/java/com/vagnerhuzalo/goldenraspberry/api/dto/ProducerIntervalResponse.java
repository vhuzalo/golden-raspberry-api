package com.vagnerhuzalo.goldenraspberry.api.dto;

import java.util.List;

public record ProducerIntervalResponse(
    List<ProducerIntervalItemResponse> min,
    List<ProducerIntervalItemResponse> max
) {
}