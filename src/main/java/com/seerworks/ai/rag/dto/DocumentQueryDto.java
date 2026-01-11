package com.seerworks.ai.rag.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class DocumentQueryDto extends BaseDto {
    private String query;
    private int topChunksCount = 6;
}
