package controller;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
public class DemoController {

    private final ChatModel chatModel;

    public AiController(ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    @GetMapping(value = "/api/v1/ai/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<String>> getStreamResponse(
            @RequestParam String message) {

        return chatModel.stream(new Prompt(message))
                .map(response -> response.getResult()
                        .getOutput()
                        .getText())
                .filter(text -> text != null && !text.isBlank())
                .map(text -> ServerSentEvent.<String>builder()
                        .data(text)
                        .build());
    }
}