





package com.jobportal.service;

import com.jobportal.model.ChatHistory;
import com.jobportal.model.User;
import com.jobportal.repository.ChatHistoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.*;

@Service
public class ChatService {

    @Autowired
    private ChatHistoryRepository chatRepo;

    private final RestTemplate restTemplate = new RestTemplate();

    // 🔑 Load your keys from application.properties
    @Value("${rapidapi.key}")
    private String RAPIDAPI_KEY;

    @Value("${jooble.api.key}")
    private String JOOBLE_API_KEY;

    // ✅ Main function to process chat
    public ChatHistory processChat(User user, String prompt) {
        ChatHistory chat = new ChatHistory();
        chat.setUser(user);
        chat.setPrompt(prompt);

        String response = fetchJobData(prompt);
        chat.setResponse(response);

        return chatRepo.save(chat);
    }

    // ✅ Get chat history
    public List<ChatHistory> getChatHistory(Long userId) {
        return chatRepo.findByUserIdOrderByCreatedAtDesc(userId);
    }

    // 🔍 Core function: Fetch job data with fallback
    private String fetchJobData(String query) {
        StringBuilder result = new StringBuilder();

        try {
            // 1️⃣ Try JSearch (RapidAPI)
            List<String> jobsFromRapid = fetchFromRapidAPI(query);
            if (!jobsFromRapid.isEmpty()) {
                result.append("💼 **Top Jobs from RapidAPI (JSearch):**\n\n");
                jobsFromRapid.forEach(job -> result.append(job).append("\n"));
            } else {
                result.append("⚠️ No results from RapidAPI.\n");
            }

            // 2️⃣ Try Jooble (always as a fallback or to merge)
            List<String> jobsFromJooble = fetchFromJooble(query);
            if (!jobsFromJooble.isEmpty()) {
                result.append("\n🌐 **Additional Jobs from Jooble:**\n\n");
                jobsFromJooble.forEach(job -> result.append(job).append("\n"));
            }

            // If both empty
            if (jobsFromRapid.isEmpty() && jobsFromJooble.isEmpty()) {
                return "⚠️ Sorry, no job listings found for your query: \"" + query + "\".";
            }

            return result.toString();

        } catch (Exception e) {
            return "⚠️ Error fetching job data: " + e.getMessage();
        }
    }

    // 🚀 Fetch from RapidAPI (JSearch)
    private List<String> fetchFromRapidAPI(String query) {
        List<String> jobs = new ArrayList<>();
        try {
            String url = "https://jsearch.p.rapidapi.com/search?query=" + query + "&page=1&num_pages=1";

            HttpHeaders headers = new HttpHeaders();
            headers.set("x-rapidapi-host", "jsearch.p.rapidapi.com");
            headers.set("x-rapidapi-key", RAPIDAPI_KEY);

            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);

            JSONObject json = new JSONObject(response.getBody());
            JSONArray data = json.optJSONArray("data");

            if (data != null) {
                for (int i = 0; i < Math.min(data.length(), 5); i++) {
                    JSONObject job = data.getJSONObject(i);
                    String title = job.optString("job_title", "N/A");
                    String company = job.optString("employer_name", "N/A");
                    String location = job.optString("job_city", "Unknown");
                    String link = job.optString("job_apply_link", "#");

                    jobs.add("• " + title + " at " + company + " (" + location + ")\n🔗 Apply: " + link + "\n");
                }
            }

        } catch (Exception e) {
            System.out.println("RapidAPI Error: " + e.getMessage());
        }
        return jobs;
    }

    // 🌍 Fetch from Jooble API
    private List<String> fetchFromJooble(String query) {
        List<String> jobs = new ArrayList<>();
        try {
            String url = "https://jooble.org/api/" + JOOBLE_API_KEY;
            JSONObject body = new JSONObject();
            body.put("keywords", query);
            body.put("page", 1);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<String> entity = new HttpEntity<>(body.toString(), headers);

            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);
            JSONObject json = new JSONObject(response.getBody());
            JSONArray jobsArray = json.optJSONArray("jobs");

            if (jobsArray != null) {
                for (int i = 0; i < Math.min(jobsArray.length(), 5); i++) {
                    JSONObject job = jobsArray.getJSONObject(i);
                    String title = job.optString("title", "N/A");
                    String company = job.optString("company", "N/A");
                    String location = job.optString("location", "Unknown");
                    String link = job.optString("link", "#");

                    jobs.add("• " + title + " at " + company + " (" + location + ")\n🔗 Apply: " + link + "\n");
                }
            }

        } catch (Exception e) {
            System.out.println("Jooble Error: " + e.getMessage());
        }
        return jobs;
    }
}

