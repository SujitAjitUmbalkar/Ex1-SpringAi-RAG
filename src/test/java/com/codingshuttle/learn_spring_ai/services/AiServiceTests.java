package com.codingshuttle.learn_spring_ai.services;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class AiServiceTests
{
    @Autowired
    private AiService aiService;

    @Test
    public void testGetJokes()
    {
        var jokes = aiService.getJoke("cat");
        System.out.println(jokes);
    }

}
