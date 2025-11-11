package com.enbraun.assignment.utils;

import com.enbraun.assignment.dto.CursorDto;
import com.enbraun.assignment.dto.FeedsResponseDto;
import com.enbraun.assignment.emums.CategoryEnum;
import com.enbraun.assignment.emums.SegmentEnum;
import com.enbraun.assignment.entity.Users;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class FeedsServiceUtils {

    private final ObjectMapper objectMapper;

    public List<CategoryEnum> getCategoriesForSegment(SegmentEnum segment, Users user) {
        if (SegmentEnum.PERSONALIZED.equals(segment)) {
            if (user.getPreferredCategory() == null) {
                return CategoryEnum.allCategories();
            }
            return List.of(user.getPreferredCategory());
        } else {
            return segment.getCategories();
        }
    }

    public CursorDto getCursor(String cursor) {
        CursorDto cursorDto = new CursorDto();
        if (cursor == null || cursor.isBlank()) {
            return cursorDto;
        }

        try {
            String json = new String(Base64.getUrlDecoder().decode(cursor), StandardCharsets.UTF_8);
            return objectMapper.readValue(json, CursorDto.class);
        } catch (Exception e) {
            log.error("Error parsing cursor: {}", cursor, e);
            return cursorDto;
        }
    }


    public String getCursorEncoded(List<FeedsResponseDto> feeds) {
        if (feeds.isEmpty()) {
            return null;
        }
        FeedsResponseDto lastFeed = feeds.get(feeds.size() - 1);
        CursorDto cursorDto = CursorDto.builder()
                .id(lastFeed.getId())
                .ts(lastFeed.getTs())
                .personalisedScore(lastFeed.getPersonalisedScore())
                .build();
        try {
            return Base64.getUrlEncoder().encodeToString(objectMapper.writeValueAsBytes(cursorDto));
        } catch (Exception e) {
            log.error("Error encoding cursor: {}", cursorDto, e);
            return null;
        }
    }
}
