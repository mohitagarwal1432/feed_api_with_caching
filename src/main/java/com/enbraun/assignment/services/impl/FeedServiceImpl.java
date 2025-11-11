package com.enbraun.assignment.services.impl;

import com.enbraun.assignment.dto.FeedsApiResponseDto;
import com.enbraun.assignment.dto.FeedsResponseDto;
import com.enbraun.assignment.emums.SegmentEnum;
import com.enbraun.assignment.repositories.FeedsRepositoryCustom;
import com.enbraun.assignment.services.FeedService;
import com.enbraun.assignment.utils.FeedsServiceUtils;
import com.enbraun.assignment.utils.RedisCacheUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class FeedServiceImpl implements FeedService {
    private final FeedsRepositoryCustom feedsRepository;
    private final RedisCacheUtils redisCacheUtils;
    private final FeedsServiceUtils feedsServiceUtils;

    private final String FEED_CACHE_KEY_PREFIX = "feedCache:";
    private final long FEED_CACHE_TTL_SECONDS = 300; // 5 minutes

    public Object getFeedData(Long userId, String region, SegmentEnum segment, int limit, String cursor) {
        log.info("Fetching feed data for userId: {}, region: {}, segment: {}, limit: {}, cursor: {}",
                userId, region, segment, limit, cursor);

        String key = FEED_CACHE_KEY_PREFIX + userId + ":" + region + ":" + segment + ":" + limit + ":" + (cursor == null ? "null" : cursor);
        return redisCacheUtils.get(key, FeedsApiResponseDto.class, FEED_CACHE_TTL_SECONDS, () -> {
            Pageable pageable = PageRequest.of(0, limit);
            Page<FeedsResponseDto> feedsPage = feedsRepository.fetchFeedData(userId, region, segment, cursor, pageable);
            List<FeedsResponseDto> feeds = feedsPage == null ? List.of() : feedsPage.getContent();

            return FeedsApiResponseDto.builder()
                    .items(feeds)
                    .cursor(feedsServiceUtils.getCursorEncoded(feeds))
                    .build();
        });

    }
}
