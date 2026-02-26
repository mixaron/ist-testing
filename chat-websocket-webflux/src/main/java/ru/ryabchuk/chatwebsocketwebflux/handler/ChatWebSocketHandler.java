package ru.ryabchuk.chatwebsocketwebflux.handler;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.socket.WebSocketHandler;
import org.springframework.web.reactive.socket.WebSocketMessage;
import org.springframework.web.reactive.socket.WebSocketSession;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.ryabchuk.chatwebsocketwebflux.model.ChatMessage;
import ru.ryabchuk.chatwebsocketwebflux.service.ChatRoomService;
import tools.jackson.databind.ObjectMapper;

import java.util.Arrays;

@Component
@RequiredArgsConstructor
public class ChatWebSocketHandler implements WebSocketHandler {

    private final ObjectMapper objectMapper;
    private final ChatRoomService chatRoomService;

    @Override
    public Mono<Void> handle(WebSocketSession session) {

        String roomId = getRoomId(session);

        if (roomId == null) {
            return session.close();
        }

        Flux<WebSocketMessage> output = chatRoomService.getRoomFlux(roomId)
                .map(this::serialize)
                .map(session::textMessage);

        Mono<Void> input = session.receive()
                .filter(msg -> msg.getType() == WebSocketMessage.Type.TEXT)
                .map(WebSocketMessage::getPayloadAsText)
                .flatMap(text -> deserialize(text)
                        .doOnNext(msg -> chatRoomService.send(roomId, msg))
                        .then()
                )
                .then();

        return session.send(output)
                .and(input);
    }

    private String getRoomId(WebSocketSession session) {
        return session.getHandshakeInfo()
                .getUri()
                .getQuery() == null
                ? null
                : Arrays.stream(session.getHandshakeInfo()
                        .getUri()
                        .getQuery()
                        .split("&"))
                .map(param -> param.split("="))
                .filter(arr -> arr.length == 2 && arr[0].equals("roomId"))
                .map(arr -> arr[1])
                .findFirst()
                .orElse(null);
    }

    private Mono<ChatMessage> deserialize(String text) {
        try {
            ChatMessage message = objectMapper.readValue(text, ChatMessage.class);
            return Mono.just(message);
        } catch (Exception e) {
            return Mono.empty();
        }
    }

    private String serialize(ChatMessage message) {
        try {
            return objectMapper.writeValueAsString(message);
        } catch (Exception e) {
            return "{\"error\":\"serialization failed\"}";
        }
    }
}