//
//
//package com.jobportal.service;
//
//import com.jobportal.model.ChatHistory;
//import com.jobportal.model.User;
//import com.jobportal.repository.ChatHistoryRepository;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.http.*;
//import org.springframework.stereotype.Service;
//import org.springframework.web.client.RestTemplate;
//import org.json.JSONObject;
//
//import java.util.*;
//
//@Service
//public class JobSearchService {
//
//    private final ChatHistoryRepository chatRepo;
//    private final RestTemplate restTemplate = new RestTemplate();
//
//    @Value("${rapidapi.key}")
//    private String rapidApiKey;
//
//    public JobSearchService(ChatHistoryRepository chatRepo) {
//        this.chatRepo = chatRepo;
//    }
//
//    // 🔹 Unified process for user prompt
//    public ChatHistory processChat(User user, String prompt) {
//        ChatHistory chat = new ChatHistory();
//        chat.setUser(user);
//        chat.setPrompt(prompt);
//
//        String response = getAggregatedJobs(prompt);
//        chat.setResponse(response);
//
//        return chatRepo.save(chat);
//    }
//
//    // 🔹 Fetch previous chats
//    public List<ChatHistory> getChatHistory(Long userId) {
//        return chatRepo.findByUserIdOrderByCreatedAtDesc(userId);
//    }
//
//    // 🔹 Combine results from multiple RapidAPI sources
//    private String getAggregatedJobs(String query) {
//        List<String> jobResults = new ArrayList<>();
//
//        // Common headers for RapidAPI
//        HttpHeaders headers = new HttpHeaders();
//        headers.set("x-rapidapi-key", rapidApiKey);
//        headers.set("x-rapidapi-host", "");
//        headers.setContentType(MediaType.APPLICATION_JSON);
//
//        try {
//            // ✅ 1. Indeed
//            String indeedUrl = "https://indeed-scraper-api.p.rapidapi.com/api/job";
//            headers.set("x-rapidapi-host", "indeed-scraper-api.p.rapidapi.com");
//            JSONObject body = new JSONObject();
//            JSONObject scraper = new JSONObject();
//            scraper.put("maxRows", 10);
//            scraper.put("query", query);
//            scraper.put("location", "India");
//            scraper.put("country", "in");
//            body.put("scraper", scraper);
//
//            HttpEntity<String> entity = new HttpEntity<>(body.toString(), headers);
//            ResponseEntity<String> indeedRes = restTemplate.exchange(indeedUrl, HttpMethod.POST, entity, String.class);
//            jobResults.add("Indeed:\n" + trimResponse(indeedRes.getBody()));
//
//            // ✅ 2. LinkedIn
//            String linkedInUrl = "https://linkedin-jobs-api2.p.rapidapi.com/active-jb-1h";
//            headers.set("x-rapidapi-host", "linkedin-jobs-api2.p.rapidapi.com");
//            HttpEntity<Void> linkedEntity = new HttpEntity<>(headers);
//            ResponseEntity<String> linkedRes = restTemplate.exchange(linkedInUrl, HttpMethod.GET, linkedEntity, String.class);
//            jobResults.add("LinkedIn:\n" + trimResponse(linkedRes.getBody()));
//
//            // ✅ 3. Upwork Freelance
//            String upworkUrl = "https://upwork-jobs-api2.p.rapidapi.com/active-freelance-1h?limit=10";
//            headers.set("x-rapidapi-host", "upwork-jobs-api2.p.rapidapi.com");
//            ResponseEntity<String> upworkRes = restTemplate.exchange(upworkUrl, HttpMethod.GET, linkedEntity, String.class);
//            jobResults.add("Upwork:\n" + trimResponse(upworkRes.getBody()));
//
//            // ✅ 4. Glassdoor (Interview details example)
//            String glassdoorUrl = "https://glassdoor-real-time.p.rapidapi.com/companies/interview-details?interviewId=19018219";
//            headers.set("x-rapidapi-host", "glassdoor-real-time.p.rapidapi.com");
//            ResponseEntity<String> glassdoorRes = restTemplate.exchange(glassdoorUrl, HttpMethod.GET, linkedEntity, String.class);
//            jobResults.add("Glassdoor:\n" + trimResponse(glassdoorRes.getBody()));
//
//        } catch (Exception e) {
//            return "⚠️ Error fetching jobs: " + e.getMessage();
//        }
//
//        return String.join("\n\n", jobResults);
//    }
//
//    // Helper to shorten raw JSON output
//    private String trimResponse(String json) {
//        if (json == null) return "No response.";
//        return json.length() > 500 ? json.substring(0, 500) + "..." : json;
//    }
//}











































package com.jobportal.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.json.JSONObject;
import org.json.JSONArray;

import java.util.*;

@Service
public class JobSearchService {

    @Value("${rapidapi.key}")
    private String rapidApiKey;

    private final RestTemplate restTemplate = new RestTemplate();

    public String searchJobs(String query) {
        List<String> results = new ArrayList<>();

        // ✅ 1. Indeed Scraper API
        try {
            String indeedUrl = "https://indeed-scraper-api.p.rapidapi.com/api/job";
            JSONObject body = new JSONObject();
            JSONObject scraper = new JSONObject();
            scraper.put("maxRows", 10);
            scraper.put("query", query);
            scraper.put("location", "India");
            scraper.put("jobType", "fulltime");
            scraper.put("radius", "50");
            scraper.put("sort", "relevance");
            scraper.put("fromDays", "7");
            scraper.put("country", "in");
            body.put("scraper", scraper);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("x-rapidapi-host", "indeed-scraper-api.p.rapidapi.com");
            headers.set("x-rapidapi-key", rapidApiKey);

            HttpEntity<String> entity = new HttpEntity<>(body.toString(), headers);
            ResponseEntity<String> response = restTemplate.exchange(indeedUrl, HttpMethod.POST, entity, String.class);

            JSONObject json = new JSONObject(response.getBody());
            JSONArray jobs = json.optJSONArray("jobs");
            if (jobs != null) {
                for (int i = 0; i < Math.min(jobs.length(), 5); i++) {
                    JSONObject job = jobs.getJSONObject(i);
                    results.add("🔹 " + job.optString("title") + " — " + job.optString("company") + 
                                "\nApply: " + job.optString("url"));
                }
            }
        } catch (Exception e) {
            results.add("⚠️ Indeed API error: " + e.getMessage());
        }

        // ✅ 2. LinkedIn Jobs API
        try {
            String url = "https://linkedin-jobs-api2.p.rapidapi.com/active-jb-1h";
            HttpHeaders headers = new HttpHeaders();
            headers.set("x-rapidapi-host", "linkedin-jobs-api2.p.rapidapi.com");
            headers.set("x-rapidapi-key", rapidApiKey);

            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, new HttpEntity<>(headers), String.class);
            JSONObject json = new JSONObject(response.getBody());
            JSONArray jobs = json.optJSONArray("data");

            if (jobs != null) {
                for (int i = 0; i < Math.min(jobs.length(), 5); i++) {
                    JSONObject job = jobs.getJSONObject(i);
                    results.add("💼 " + job.optString("title") + " — " + job.optString("company"));
                }
            }
        } catch (Exception e) {
            results.add("⚠️ LinkedIn API error: " + e.getMessage());
        }

        if (results.isEmpty()) {
            return "No job data found for query: " + query;
        }

        return String.join("\n\n", results);
    }
}

