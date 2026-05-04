package com.incapp.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class AIService {
	private final ChatClient chatClient;

    public AIService(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    public AIResponse classifyComplaint(String complaintText) {

        // Step 1: Build Prompt
        String prompt = """
        	    You are a strict AI classifier.

        	    Classify the complaint into JSON ONLY.

        	    Fields:
        	    - complaintText
        	    - title 
        	    - category
        	    - priority (Low, Medium, High, Critical)
        	    - department

        	    Departments:
        	    Sanitation, Road, Electricity, Water, Traffic, Sewerage & Drainage, Parks & Horticulture, Animal Control, Building & Encroachment, Fire & Emergency, Health, Parking , IT

        	    Complaint:
        	    """+complaintText+"""

        	    Return ONLY JSON. No explanation.
        	    Give department strictly accourding to given Departments only.
        	    """;

        // Step 2: Call AI (Spring AI)
        String response = chatClient.prompt()
                .user(prompt)
                .call()
                .content();
        
        System.out.println(response);

        return AIResponseParser.parse(response);
    }
}