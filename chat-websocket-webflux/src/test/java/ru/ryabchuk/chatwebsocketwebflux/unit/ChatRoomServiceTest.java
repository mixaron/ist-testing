package ru.ryabchuk.chatwebsocketwebflux.unit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;
import ru.ryabchuk.chatwebsocketwebflux.model.ChatMessage;
import ru.ryabchuk.chatwebsocketwebflux.service.ChatRoomService;

import java.time.Duration;
import java.time.LocalTime;

@ExtendWith(SpringExtension.class)
class ChatRoomServiceTest {

    private ChatRoomService chatRoomService;

    @BeforeEach
    void setup() {
        chatRoomService = new ChatRoomService();
    }

    @Test
    void shouldCreateRoom() {
        chatRoomService.createRoom("room1");

        Flux<ChatMessage> flux = chatRoomService.getRoomFlux("room1");

        StepVerifier.create(flux)
                .thenCancel()
                .verify();
    }

    @Test
    void shouldDeleteRoom() {
        chatRoomService.createRoom("room1");
        chatRoomService.deleteRoom("room1");

        StepVerifier.create(chatRoomService.getRoomFlux("room1"))
                .expectError(IllegalStateException.class)
                .verify();
    }

    @Test
    void shouldDeliverMessageToSubscribers() {
        chatRoomService.createRoom("room1");

        ChatMessage message = new ChatMessage("user", "hello", LocalTime.now());

        Flux<ChatMessage> flux = chatRoomService.getRoomFlux("room1");

        StepVerifier.create(flux)
                .then(() -> chatRoomService.send("room1", message))
                .expectNextMatches(msg ->
                        msg.getSender().equals("user") &&
                                msg.getMessage().equals("hello"))
                .thenCancel()
                .verify();
    }

    @Test
    void ShouldNotLeakMessageBetweenRooms() {
        chatRoomService.createRoom("room1");
        chatRoomService.createRoom("room2");

        ChatMessage message = new ChatMessage("user", "hello", LocalTime.now());

        StepVerifier.create(chatRoomService.getRoomFlux("room2"))
                .then(() -> chatRoomService.send("room1", message))
                .expectNoEvent(Duration.ofMillis(300))
                .thenCancel()
                .verify();
    }
}
