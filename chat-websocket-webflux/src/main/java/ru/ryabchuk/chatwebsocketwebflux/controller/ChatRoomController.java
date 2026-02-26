package ru.ryabchuk.chatwebsocketwebflux.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import ru.ryabchuk.chatwebsocketwebflux.service.ChatRoomService;

@RestController
@RequestMapping("/rooms")
@RequiredArgsConstructor
public class ChatRoomController {

    private final ChatRoomService chatService;

    @PostMapping("/{roomId}")
    public Mono<Void> create(@PathVariable String roomId) {
        chatService.createRoom(roomId);
        return Mono.empty();
    }

    @DeleteMapping("/{roomId}")
    public Mono<Void> delete(@PathVariable String roomId) {
        chatService.deleteRoom(roomId);
        return Mono.empty();
    }
}