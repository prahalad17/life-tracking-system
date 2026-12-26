package com.base.dto.response;

import com.base.entity.LifePillar;
import java.util.UUID;

public record LifePillarResponse(UUID id, String code, String name, String description, String icon,
                                 int displayOrder, boolean active, Long version) {
    public static LifePillarResponse from(LifePillar pillar) {
        return new LifePillarResponse(pillar.getId(), pillar.getCode(), pillar.getName(), pillar.getDescription(),
                pillar.getIcon(), pillar.getDisplayOrder(), pillar.isActive(), pillar.getVersion());
    }
}
