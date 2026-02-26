package ru.ryabchuk.chatwebsocketwebflux.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalTime;

@Getter
@Setter
@AllArgsConstructor
public class ChatMessage {
    private String sender;
    private String message;
    private LocalTime time;
}
