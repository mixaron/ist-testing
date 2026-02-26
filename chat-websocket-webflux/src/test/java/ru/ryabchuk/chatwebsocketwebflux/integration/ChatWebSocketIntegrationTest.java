package ru.ryabchuk.chatwebsocketwebflux.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.web.reactive.socket.WebSocketMessage;
import org.springframework.web.reactive.socket.client.ReactorNettyWebSocketClient;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import ru.ryabchuk.chatwebsocketwebflux.model.ChatMessage;
import ru.ryabchuk.chatwebsocketwebflux.service.ChatRoomService;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.time.LocalTime;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ChatWebSocketIntegrationTest {

    @LocalServerPort
    int port;

    @Autowired
    ChatRoomService chatRoomService;

    @Test
    void shouldSendMessageBetweenTwoClients() {

        chatRoomService.createRoom("room1");

        ReactorNettyWebSocketClient client = new ReactorNettyWebSocketClient();
        ObjectMapper mapper = new ObjectMapper();

        URI uri = URI.create("ws://localhost:" + port + "/chat/ws?roomId=room1");

        ChatMessage message = new ChatMessage("user1", "hello", LocalTime.now());

        Mono<String> receiveMono =
                client.execute(uri, session ->
                                session.receive()
                                        .map(WebSocketMessage::getPayloadAsText)
                                        .next()
                                        .doOnNext(System.out::println)
                                        .then()
                        )
                        .thenReturn("done");

        Mono<Void> sendMono =
                client.execute(uri, session ->
                        session.send(
                                Mono.just(session.textMessage(
                                        mapper.writeValueAsString(message)
                                ))
                        )
                );

        StepVerifier.create(
                        Mono.when(sendMono, receiveMono)
                )
                .verifyComplete();
    }
}