package com.enbraun.assignment.entity;

import com.enbraun.assignment.emums.CategoryEnum;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "feeds", indexes = {
        @Index(name = "idx_feeds_region_score_ts_id",
                columnList = "region, global_score DESC, created_at DESC, id DESC"),
        @Index(name = "idx_feeds_category_region_score_ts_id",
                columnList = "category, region, global_score DESC, created_at DESC, id DESC")
})
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class Feeds extends BaseEntity {

    private String title;

    private String region;

    @Enumerated(EnumType.STRING)
    private CategoryEnum category;

    //Note: I have used global score to consider the post score, which can be considered based on multiple factors
    // like likes, comments, shares etc.
    private Double globalScore;

    @Column(columnDefinition = "TEXT")
    private String metaJson;
}
