package com.base.util;

import com.base.exception.BadRequestException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public final class ApiPaging {
    private ApiPaging() { }

    public static Pageable descending(int page, int size, String field) {
        if (page < 0) throw new BadRequestException("page must be zero or greater");
        if (size < 1 || size > 100) throw new BadRequestException("size must be between 1 and 100");
        if ((long) page * size > 1_000_000L) throw new BadRequestException("page offset is too large");
        return PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, field));
    }
}
