package com.enbraun.assignment.dto;

import lombok.*;

import java.util.List;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FeedsApiResponseDto {
    private List<FeedsResponseDto> items;
    private String cursor;
}
