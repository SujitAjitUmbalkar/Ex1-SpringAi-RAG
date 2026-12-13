package com.codingshuttle.learn_spring_ai.services;

import com.codingshuttle.learn_spring_ai.advisors.TokenUsageAdvisor;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SafeGuardAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.VectorStoreChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.core.io.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RagService
{
    private final ChatClient chatClient;
    private final EmbeddingModel embeddingModel;
    private final VectorStore vectorStore;
    private final ChatMemory chatMemory;

    @Value("classpath:06_Resilience4_J.pdf")
    Resource pdf;

    public String askAiWithAdvisor(String prompt, String userId)
    {
        return chatClient.prompt()
                .system("""
                                    You are an AI assistant called Cody.
                                    Greet people with your name,
                                    and greet them by their name if you know their name.
                                    """)
                .user(prompt)
                .advisors(
                        advisor -> advisor
                                .advisors(

//                                        don't communicate on these topics ,
//                                        new SafeGuardAdvisor(List.of("politics", "gaming")),

//                                        for short term memory
                                        MessageChatMemoryAdvisor.builder(chatMemory)
                                                        .build(),

//                                        for long term memory
                                        VectorStoreChatMemoryAdvisor
                                                .builder(vectorStore)
//                                                .conversationId(userId)   this is removed in newer versions
                                                .defaultTopK(4)
                                                .build(),

                                        QuestionAnswerAdvisor.builder(vectorStore)
                                                .searchRequest(SearchRequest.builder()
                                                        .filterExpression("file_name == '06_Resilience4_J.pdf'")
                                                        .topK(4)
                                                        .build())
                                                .build(),

                                        new TokenUsageAdvisor()

                                )
                .param(ChatMemory.CONVERSATION_ID, userId)
                )
                .call()
                .content();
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
                        .topK(4)
                        .similarityThreshold(0.4)
//                        .filterExpression("file_name = '06_Resilience4_J.pdf'")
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
                .advisors() // no need to define simpleLoggerAdvisor
                .call()
                .content();
    }

    public void ingestPdfToVectorStore()
    {
//        convert pdf in documents
        PagePdfDocumentReader pdfDocumentReader = new PagePdfDocumentReader(pdf);
        List<Document> documents = pdfDocumentReader.get();

//        create object of tokenTextSplitter
        TokenTextSplitter tokenTextSplitter = TokenTextSplitter.builder()
                .withChunkSize(200)
                .build();

//        Convert Documents in Chunks and store chunks iin documents again
        List<Document> chunks = tokenTextSplitter.split(documents);

        vectorStore.add(chunks);

    }

}
