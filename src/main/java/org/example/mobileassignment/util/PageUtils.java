package org.example.mobileassignment.util;

import org.example.mobileassignment.dto.request.PageRequestDto;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public class PageUtils {

    public static Pageable buildPageable(PageRequestDto dto) {
        Sort sort = dto.getSortDir().equalsIgnoreCase("asc")
                ? Sort.by(dto.getSortBy()).ascending()
                : Sort.by(dto.getSortBy()).descending();
        return PageRequest.of(dto.getPage(), dto.getSize(), sort);
    }
}
