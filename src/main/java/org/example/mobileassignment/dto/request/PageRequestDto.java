package org.example.mobileassignment.dto.request;

import lombok.Data;

@Data
public class PageRequestDto {

    private int page = 0;

    private int size = 20;

    private String sortBy = "createdAt";

    private String sortDir = "desc";
}
