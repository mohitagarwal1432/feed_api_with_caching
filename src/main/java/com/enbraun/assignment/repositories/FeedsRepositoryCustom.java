package com.enbraun.assignment.repositories;

import com.enbraun.assignment.dto.FeedsResponseDto;
import com.enbraun.assignment.emums.SegmentEnum;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface FeedsRepositoryCustom {
    Page<FeedsResponseDto> fetchFeedData(Long userId, String region, SegmentEnum segment, String cursor, Pageable pageable);
}