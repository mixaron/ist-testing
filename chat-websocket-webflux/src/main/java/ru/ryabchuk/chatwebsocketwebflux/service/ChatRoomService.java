package ru.ryabchuk.chatwebsocketwebflux.service;

import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;
import ru.ryabchuk.chatwebsocketwebflux.model.ChatMessage;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ChatRoomService {

    private final Map<String, Sinks.Many<ChatMessage>> rooms = new ConcurrentHashMap<>();

    public void createRoom(String roomId) {
        rooms.putIfAbsent(roomId,
                Sinks.many().multicast().onBackpressureBuffer(1000));
    }

    public void deleteRoom(String roomId) {
        Sinks.Many<ChatMessage> sink = rooms.remove(roomId);
        if (sink != null) {
            sink.tryEmitComplete();
        }
    }

    public Flux<ChatMessage> getRoomFlux(String roomId) {
        Sinks.Many<ChatMessage> sink = rooms.get(roomId);
        if (sink == null) {
            return Flux.error(new IllegalStateException("Room not found"));
        }
        return sink.asFlux();
    }

    public void send(String roomId, ChatMessage message) {
        rooms.get(roomId).tryEmitNext(message);
    }
}