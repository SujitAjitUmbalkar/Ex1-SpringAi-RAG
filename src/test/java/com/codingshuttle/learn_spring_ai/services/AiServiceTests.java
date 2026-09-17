package com.codingshuttle.learn_spring_ai.services;

import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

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

    @Test
    public void testEmbeddings()
    {
        var embeddings = aiService.getEmbedding("convert it in vectors ");
        System.out.println("length of embedded vectors "+ embeddings.length);
        for (var e : embeddings)
        {
            System.out.print(e+ " ");
        }
    }

    @Test
    public void testStoreData()
    {
        aiService.ingestDataToVectorStore();
    }

    @Test
    public void testSimilaritySearch()
    {
       List<Document> similarities =  aiService.similaritySearch("thief");

       for(Document d : similarities)
       {
           System.out.println(d);
       }
    }

//    @Test
//    public void testAskAi()
//    {
//     String response = aiService.askAi("are you giving answers from your database or from my documents , let me know ");
//       System.out.println(response);
//    }

}
