package com.ozaki.backend.dto.response;

import com.ozaki.backend.entity.LogLevel;

public class LevelCountResponse {

    private LogLevel level;
    private Long count;

    public LevelCountResponse(LogLevel level, Long count) {
        this.level = level;
        this.count = count;
    }

    public LogLevel getLevel() {
        return level;
    }

    public void setLevel(LogLevel level) {
        this.level = level;
    }

    public Long getCount() {
        return count;
    }

    public void setCount(Long count) {
        this.count = count;
    }
}
