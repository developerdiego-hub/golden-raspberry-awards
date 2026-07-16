package com.outsera.dto;

import java.util.List;

public record IntervalResponseDto(
        List<ProducerIntervalDto> min,
        List<ProducerIntervalDto> max
) {}
