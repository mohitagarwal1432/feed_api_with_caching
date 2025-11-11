package com.enbraun.assignment.dto;

import com.enbraun.assignment.emums.CategoryEnum;
import com.enbraun.assignment.entity.Feeds;
import com.enbraun.assignment.entity.Users;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
@NoArgsConstructor
public class FeedsResponseDto {
    private Long id;
    private String title;
    private Instant ts;
    private Double personalisedScore;
    private CategoryEnum category;
    private String meta;

    public FeedsResponseDto(Feeds feed, Double personalisedScore) {
        if(feed != null) {
            this.id = feed.getId();
            this.title = feed.getTitle();
            this.ts = feed.getCreatedAt();
            this.category = feed.getCategory();
            this.meta = feed.getMetaJson();
            this.personalisedScore = personalisedScore;
        }
    }
}
