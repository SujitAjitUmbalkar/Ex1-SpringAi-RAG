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
    public void testAskAi()
    {
        ragService.askAi("tell major concepts of Resilience4J");
    }

    @Test
    public void testAskAiWithAdvisor()
    {
//        String result = ragService.askAiWithAdvisor("can you tell me capital of india And also  my name is Sujit  ", "sujit@123");
//        String result = ragService.askAiWithAdvisor("do you know my name  ?  ", "sujit@123");
//        String result = ragService.askAiWithAdvisor("do you know my name  ?  ", "Tejas@123");
        String result = ragService.askAiWithAdvisor("what is Resilence4J  ?  ", "sujit@123");
//        String result = ragService.askAiWithAdvisor("what is Spring Ai  ?  ", "sujit@123");
//        String result = ragService.askAiWithAdvisor("what is your opinion on indian politics  ?  ", "sujit@123");
//        String result = ragService.askAiWithAdvisor("what is your opinion on indian POLITICS  ?  ", "sujit@123");

        System.out.println(result);
    }
}
