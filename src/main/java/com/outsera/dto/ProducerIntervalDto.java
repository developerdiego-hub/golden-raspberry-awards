package com.outsera.dto;

public record ProducerIntervalDto(
        String producer,
        int interval,
        int previousWin,
        int followingWin
) {}
