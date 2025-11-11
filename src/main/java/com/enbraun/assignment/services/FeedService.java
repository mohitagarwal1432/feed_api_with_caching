package com.enbraun.assignment.services;


import com.enbraun.assignment.emums.SegmentEnum;

public interface FeedService {
    Object getFeedData(Long userId, String region, SegmentEnum segment, int limit, String cursor);
}
