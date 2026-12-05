package com.codingshuttle.learn_spring_ai.services;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class RagServiceTests
{
    @Autowired
    RagService ragService;

    @Test
    public void testIngest()        // this should run only once , otherwise it will store again
    {
     ragService.ingestPdfToVectorStore();
    }

    @Test
    public void testAskAi()        // this should run only once , otherwise it will store again
    {
        ragService.askAi("tell major concepts of Resilience4J");
    }

    @Test
    public void testAskAiWithAdvisor()        // this should run only once , otherwise it will store again
    {
        String result = ragService.askAiWithAdvisor("capital of india is  ", "sujit@123");
        System.out.println(result);
    }
}
