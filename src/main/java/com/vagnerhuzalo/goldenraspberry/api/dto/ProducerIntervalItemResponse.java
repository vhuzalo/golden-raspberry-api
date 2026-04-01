package com.vagnerhuzalo.goldenraspberry.api.dto;

public record ProducerIntervalItemResponse(
    String producer,
    int interval,
    int previousWin,
    int followingWin
) {
}