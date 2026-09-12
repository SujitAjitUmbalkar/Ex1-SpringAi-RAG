package com.codingshuttle.learn_spring_ai.services;

import com.codingshuttle.learn_spring_ai.dto.Joke;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class AiService
{
    // ChatClient is injected by Spring.
    // It is used to communicate with the configured AI model.
    private final ChatClient chatClient;

    public String getJoke(String topic)
    {
        // System prompt: defines how the AI should behave ,  and what kind of response we want.
        String systemPrompt = """
                You are a sarcastic joker, you make poetic jokes in 4 lines.
                You don't make jokes about politics.
                Give a joke on the topic: {topic}
                """;

        // Creates a PromptTemplate so that we can replace placeholders such as {topic}.
        PromptTemplate promptTemplate = new PromptTemplate(systemPrompt);

        // Replaces {topic} with the actual topic provided by the user.
        String renderedText = promptTemplate.render(Map.of("topic", topic));

        // Send the rendered prompt to the AI model.
        var response = chatClient.prompt()

                // Sets the user's prompt/message.
                .user(renderedText)

                // Adds an advisor that logs the AI request/response.
                .advisors(new SimpleLoggerAdvisor())

                // Sends the request to the AI model.
                .call()

                // Converts the AI's response into the Joke Java object.
                .entity(Joke.class);

        // Returns the generated joke as text.
        return response.text();
    }
}