package com.enbraun.assignment.controller;

import com.enbraun.assignment.emums.SegmentEnum;
import com.enbraun.assignment.services.FeedService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/feed")
@RequiredArgsConstructor
public class FeedController {

    private final FeedService feedService;

    @GetMapping("/")
    public Object getFeedData(@RequestParam Long userId, @RequestParam(required = false) String region, @RequestParam SegmentEnum segment,
                              @RequestParam int limit, @RequestParam(required = false) String cursor) {
        return feedService.getFeedData(userId, region, segment, limit, cursor);
    }
}
