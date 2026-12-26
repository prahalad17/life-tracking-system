package com.base.dto.response;

import com.base.entity.Mood;
import java.util.UUID;

public record MoodResponse(UUID id, String code, String name, String icon, int displayOrder) {
    public static MoodResponse from(Mood mood) {
        return new MoodResponse(mood.getId(), mood.getCode(), mood.getName(), mood.getIcon(), mood.getDisplayOrder());
    }
}
