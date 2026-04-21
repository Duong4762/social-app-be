package org.example.mobileassignment.controller;

import lombok.RequiredArgsConstructor;
import org.example.mobileassignment.dto.response.GeneralResponse;
import org.example.mobileassignment.dto.response.PageResponse;
import org.example.mobileassignment.dto.response.PostSearchResponse;
import org.example.mobileassignment.dto.response.SearchResultResponse;
import org.example.mobileassignment.dto.response.UserSearchResponse;
import org.example.mobileassignment.service.SearchService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/search")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;

    @GetMapping
    public GeneralResponse<SearchResultResponse> search(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        SearchResultResponse result = searchService.search(keyword, page, size);
        return GeneralResponse.success(result);
    }

    @GetMapping("/users")
    public GeneralResponse<PageResponse<UserSearchResponse>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponse<UserSearchResponse> users = searchService.getAllUsers(page, size);
        return GeneralResponse.success(users);
    }
}