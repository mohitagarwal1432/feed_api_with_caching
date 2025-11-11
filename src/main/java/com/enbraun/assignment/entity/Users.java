package com.enbraun.assignment.entity;

import com.enbraun.assignment.emums.CategoryEnum;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.*;

@Entity
@Table(name = "users")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class Users extends BaseEntity {

    private String name;

    private String region;

    // For this assignment, assuming each user has only one preferred category.
    // I will use this to return the personalised post
    @Enumerated(EnumType.STRING)
    private CategoryEnum preferredCategory;
}
