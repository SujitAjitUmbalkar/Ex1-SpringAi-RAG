package com.codingshuttle.learn_spring_ai.services;

import com.codingshuttle.learn_spring_ai.dto.Joke;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import javax.print.Doc;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AiService
{
    private final ChatClient chatClient;
    private final EmbeddingModel embeddingModel;
    private final VectorStore vectorStore;

    public float[] getEmbedding(String text)
    {
        return embeddingModel.embed(text);      // only embedds (manual) , not added in store
    }

    public void ingestDataToVectorStore()
    {
//        Document document = new Document(text);
//        vectorStore.add(List.of(document));         // it internally uses embed method before adding documents in store

        List<Document> movies = List.of(
                new Document("A thief who steals corporate secrets through the use of dream-sharing technology.",
                        Map.of("title", "Inception", "genre", "Sci-Fi", "year", 2010)),

                new Document("A team of explorers travel through a wormhole in space in an attempt to ensure humanity's survival.",
                        Map.of("title", "Interstellar", "genre", "Sci-Fi", "year", 2014)),

                new Document("A poor yet passionate young man falls in love with a rich young woman, giving her a sense of freedom.",
                        Map.of("title", "The Notebook", "genre", "Romance", "year", 2004))
        );

        vectorStore.add(movies);
        vectorStore.add(springAiDocs());
    }

    public List<Document> similaritySearch(String text)
    {
        return vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(text)
                        .topK(2)
                        .similarityThreshold(0.3)
                        .build()                                    );
    }

    public String askAi(String prompt)
    {
        // 1. Create a system prompt template containing rules + {context} placeholder.
        String template = """
        You are an AI assistant helping a developer.

        Rules:
        - Use ONLY the information provided in the context
        - You MAY rephrase, summarize, and explain in natural language
        - Do NOT introduce new concepts or facts
        - If multiple context sections are relevant, combine them into a single explanation.
        - If the answer is not present, say "i Don't Know"

        Context:
        {context}

        Answer in a friendly, conversational tone.
        """;

        // 2. Search the VectorStore using the user's question to find relevant documents.
        List<Document> documents = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(prompt)
                        .topK(2)
                        .filterExpression("topic == 'ai' or topic == 'vectorstore'")
                        .build()
        );

        // 3. Extract only the text from the retrieved Documents and combine it into one context string.
        String context = documents.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n\n"));

        // 4. Insert the retrieved context into the {context} placeholder of the system prompt.
        PromptTemplate promptTemplate = new PromptTemplate(template);
        String systemPrompt = promptTemplate.render(Map.of("context", context));

        // 5. Send the system prompt containing context + the original user question to the LLM.
        return chatClient.prompt()
                .system(systemPrompt)
                .user(prompt)
                .advisors(new SimpleLoggerAdvisor())
                .call()
                .content();
    }

    public static List<Document> springAiDocs()             // dummy docs (not saving , returning)
    {
        return List.of(
                new Document(
                        "Spring AI provides abstractions like ChatClient, ChatModel, and EmbeddingModel to interact with LLMs.",
                        Map.of("topic", "ai")
                ),
                new Document(
                        "A VectorStore is used to persist embeddings and perform similarity search for retrieval augmented generation.",
                        Map.of("topic", "vectorstore")
                ),
                new Document(
                        "Retrieval Augmented Generation combines vector similarity search with prompt augmentation to reduce hallucinations.",
                        Map.of("topic", "vectorstore")
                ),
                new Document(
                        "PgVectorStore stores embeddings inside PostgreSQL using the pgvector extension.",
                        Map.of("topic", "vectorstore")
                ),
                new Document(
                        "ChatClient provides a fluent API to send prompts to language models like OpenAI or Ollama.",
                        Map.of("topic", "ai")
                )
        );

    }

    public String getJoke(String topic)
    {
        String systemPrompt = """
                You are a sarcastic joker, you make poetic jokes in 4 lines.
                You don't make jokes about politics.
                Give a joke on the topic: {topic}
                """;

        PromptTemplate promptTemplate = new PromptTemplate(systemPrompt);

        String renderedText = promptTemplate.render(Map.of("topic", topic));

        var response = chatClient.prompt()

                .user(renderedText)

                .advisors(new SimpleLoggerAdvisor())

                .call()

                .entity(Joke.class);

        return response.text();
    }
}