package org.example.mobileassignment.controller;

import lombok.RequiredArgsConstructor;
import org.example.mobileassignment.dto.request.MessageRequest;
import org.example.mobileassignment.dto.response.GeneralResponse;
import org.example.mobileassignment.service.ConversationService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/conversation")
@RequiredArgsConstructor
public class ConversationController {

    private final ConversationService conversationService;

    @PostMapping("/send-message")
    public GeneralResponse<?> sendMessage(@RequestBody MessageRequest request){
        return GeneralResponse.success("Send message successfully", conversationService.sendMessage(request));
    }

    @GetMapping("/history/{conversationId}")
    public GeneralResponse<?> getHistory(@PathVariable UUID conversationId,
                                         @RequestParam(defaultValue = "20") int size,
                                         @RequestParam(required = false)
                                             @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
                                             LocalDateTime cursorTime){
        return GeneralResponse.success(conversationService.getHistory(conversationId, size, cursorTime));
    }
}
