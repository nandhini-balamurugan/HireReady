package com.hireready.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hireready.entity.enums.DifficultyLevel;
import com.hireready.entity.enums.QuestionCategory;
import com.hireready.entity.enums.QuestionSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.*;

/**
 * Pluggable AI question generator:
 * - When AI_PROVIDER=GEMINI or OPENAI and AI_API_KEY is set, calls the live LLM API.
 * - Otherwise (or on transient API failure), uses a structured local template bank
 *   and marks source=LOCAL_TEMPLATE transparently.
 */
@Slf4j
@Service
public class LlmAiProvider implements AiProvider {

    private final String provider;
    private final String apiKey;
    private final String model;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;

    public LlmAiProvider(
            @Value("${app.ai.provider:NONE}") String provider,
            @Value("${app.ai.api-key:}") String apiKey,
            @Value("${app.ai.model:gemini-2.0-flash}") String model,
            ObjectMapper objectMapper) {
        this.provider = provider == null ? "NONE" : provider.trim().toUpperCase();
        this.apiKey = apiKey == null ? "" : apiKey.trim();
        this.model = model;
        this.objectMapper = objectMapper;
        this.restClient = RestClient.builder().build();
    }

    @Override
    public List<GeneratedQuestion> generateQuestions(
            QuestionCategory category,
            String topic,
            DifficultyLevel difficulty,
            String companyName,
            List<String> resumeSkills,
            int count) {

        int safeCount = Math.max(1, Math.min(count, 10));

        if (!apiKey.isBlank() && ("GEMINI".equals(provider) || "OPENAI".equals(provider))) {
            try {
                List<GeneratedQuestion> llmQuestions = callLlm(category, topic, difficulty, companyName, resumeSkills, safeCount);
                if (!llmQuestions.isEmpty()) {
                    return llmQuestions;
                }
            } catch (Exception ex) {
                log.warn("LLM provider {} failed, falling back to local template bank: {}", provider, ex.getMessage());
            }
        }

        return generateLocalQuestions(category, topic, difficulty, companyName, resumeSkills, safeCount);
    }

    private List<GeneratedQuestion> callLlm(
            QuestionCategory category, String topic, DifficultyLevel difficulty,
            String companyName, List<String> resumeSkills, int count) throws Exception {

        String skillContext = resumeSkills == null || resumeSkills.isEmpty()
                ? "" : " Candidate resume skills: " + String.join(", ", resumeSkills) + ".";
        String companyContext = companyName == null || companyName.isBlank()
                ? "" : " Target company style: " + companyName + ".";

        String prompt = String.format(
                "Generate %d %s interview questions on topic '%s' at %s difficulty.%s%s "
                        + "Respond ONLY with a JSON array where each element has: "
                        + "questionText (string), sampleAnswer (string), explanation (string), "
                        + "options (array of 4 strings or null for non-MCQ), correctOption (A/B/C/D or null).",
                count, category.name(), topic, difficulty.name(), companyContext, skillContext);

        String rawText;
        if ("GEMINI".equals(provider)) {
            String url = "https://generativelanguage.googleapis.com/v1beta/models/" + model
                    + ":generateContent?key=" + apiKey;
            Map<String, Object> body = Map.of(
                    "contents", List.of(Map.of("parts", List.of(Map.of("text", prompt)))));
            String resp = restClient.post().uri(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body).retrieve().body(String.class);
            JsonNode root = objectMapper.readTree(resp);
            rawText = root.path("candidates").path(0).path("content").path("parts").path(0).path("text").asText("");
        } else {
            String url = "https://api.openai.com/v1/chat/completions";
            Map<String, Object> body = Map.of(
                    "model", model.startsWith("gpt") ? model : "gpt-4o-mini",
                    "messages", List.of(Map.of("role", "user", "content", prompt)),
                    "temperature", 0.5);
            String resp = restClient.post().uri(url)
                    .header("Authorization", "Bearer " + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body).retrieve().body(String.class);
            JsonNode root = objectMapper.readTree(resp);
            rawText = root.path("choices").path(0).path("message").path("content").asText("");
        }

        // Strip markdown code fences if present
        String cleaned = rawText.replaceAll("(?s)^```(?:json)?\\s*", "").replaceAll("(?s)\\s*```$", "").trim();
        JsonNode arr = objectMapper.readTree(cleaned);
        if (!arr.isArray()) return List.of();

        List<GeneratedQuestion> out = new ArrayList<>();
        for (JsonNode item : arr) {
            List<String> opts = null;
            if (item.has("options") && item.get("options").isArray()) {
                opts = new ArrayList<>();
                for (JsonNode o : item.get("options")) opts.add(o.asText());
            }
            out.add(new GeneratedQuestion(
                    category, topic, companyName, difficulty,
                    item.path("questionText").asText(),
                    opts,
                    item.path("correctOption").isNull() ? null : item.path("correctOption").asText(null),
                    item.path("sampleAnswer").asText(),
                    item.path("explanation").asText(""),
                    QuestionSource.LLM));
        }
        return out;
    }

    private List<GeneratedQuestion> generateLocalQuestions(
            QuestionCategory category, String topic, DifficultyLevel difficulty,
            String companyName, List<String> resumeSkills, int count) {

        String effectiveTopic = (topic == null || topic.isBlank()) ? "Software Engineering" : topic.trim();
        if (category == QuestionCategory.RESUME_BASED && resumeSkills != null && !resumeSkills.isEmpty()) {
            List<GeneratedQuestion> out = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                String skill = resumeSkills.get(i % resumeSkills.size());
                out.add(new GeneratedQuestion(
                        category, skill, companyName, difficulty,
                        "In your resume you listed " + skill + ". Walk through a concrete technical problem you solved using " + skill + ", the trade-offs you evaluated, and how you tested or measured the result.",
                        null, null,
                        "Structure your answer with STAR: (1) Context & constraint, (2) Why " + skill + " fit the architecture, (3) Key implementation detail/edge case handled, (4) Measurable outcome and what you would improve next.",
                        "Interviewers ask resume-anchored questions to verify genuine depth behind every listed skill.",
                        QuestionSource.LOCAL_TEMPLATE));
            }
            return out;
        }

        List<GeneratedQuestion> templates = getLocalBank(category, effectiveTopic, difficulty, companyName);
        List<GeneratedQuestion> out = new ArrayList<>();
        for (int i = 0; i < count && i < templates.size(); i++) {
            out.add(templates.get(i));
        }
        return out;
    }

    private List<GeneratedQuestion> getLocalBank(
            QuestionCategory category, String topic, DifficultyLevel difficulty, String companyName) {
        String key = topic.toLowerCase();
        String prefix = (companyName != null && !companyName.isBlank())
                ? "[" + companyName + " style] " : "";

        if (category == QuestionCategory.APTITUDE) {
            return List.of(
                    new GeneratedQuestion(category, "Quantitative", companyName, difficulty,
                            "If a project team of 8 developers finishes a module in 15 days, how many days will 12 developers take at the same rate?",
                            List.of("8 days", "10 days", "12 days", "14 days"), "B",
                            "10 days", "Total work = 8 * 15 = 120 developer-days. 120 / 12 = 10 days.", QuestionSource.LOCAL_TEMPLATE),
                    new GeneratedQuestion(category, "Percentages", companyName, difficulty,
                            "An API latency drops from 250 ms to 175 ms after optimization. What is the percentage reduction?",
                            List.of("25%", "30%", "35%", "40%"), "B",
                            "30%", "Reduction = (250 - 175) / 250 * 100 = 75 / 250 * 100 = 30%.", QuestionSource.LOCAL_TEMPLATE),
                    new GeneratedQuestion(category, "Probability", companyName, difficulty,
                            "A box contains 3 backend and 5 frontend question cards. What is the probability of randomly picking a backend card?",
                            List.of("3/5", "3/8", "5/8", "1/3"), "B",
                            "3/8", "Favorable outcomes = 3, Total outcomes = 3 + 5 = 8.", QuestionSource.LOCAL_TEMPLATE));
        }

        if (category == QuestionCategory.LOGICAL_REASONING) {
            return List.of(
                    new GeneratedQuestion(category, "Number Series", companyName, difficulty,
                            "Find the missing term: 3, 6, 12, 24, 48, ?",
                            List.of("72", "84", "96", "108"), "C",
                            "96", "Each term doubles the previous term: 48 * 2 = 96.", QuestionSource.LOCAL_TEMPLATE),
                    new GeneratedQuestion(category, "Syllogisms", companyName, difficulty,
                            "All microservices are distributed systems. All distributed systems need monitoring. Which conclusion MUST follow?",
                            List.of("All monitoring tools are microservices", "All microservices need monitoring", "No distributed system is reliable", "Some microservices are monoliths"), "B",
                            "All microservices need monitoring", "By transitive subset logic: Microservices ⊆ Distributed Systems ⊆ Need Monitoring.", QuestionSource.LOCAL_TEMPLATE));
        }

        if (key.contains("spring")) {
            return List.of(
                    new GeneratedQuestion(category, topic, companyName, difficulty,
                            prefix + "Compare @Component, @Service, @Repository, and @RestController in Spring Boot.",
                            null, null,
                            "All are specializations of @Component detected during component scanning. @Service marks business logic, @Repository adds persistence exception translation, and @RestController combines @Controller + @ResponseBody for JSON REST endpoints.",
                            "Choosing the right stereotype communicates architectural intent and enables framework-specific behavior.", QuestionSource.LOCAL_TEMPLATE),
                    new GeneratedQuestion(category, topic, companyName, difficulty,
                            prefix + "How would you secure a stateless REST API in Spring Boot using JWT?",
                            null, null,
                            "Disable HTTP sessions (SessionCreationPolicy.STATELESS), hash passwords with BCrypt, issue signed JWTs on /login, verify Bearer tokens in a OncePerRequestFilter, populate SecurityContextHolder, and enforce role checks via requestMatchers/@PreAuthorize.",
                            "Never store raw passwords or secrets in source code; keep JWT expiration short.", QuestionSource.LOCAL_TEMPLATE),
                    new GeneratedQuestion(category, topic, companyName, difficulty,
                            prefix + "What is the N+1 query problem in Spring Data JPA and how do you solve it?",
                            null, null,
                            "Fetching N parent entities triggers N extra queries when lazy child collections are accessed in a loop. Solve using JOIN FETCH in JPQL, @EntityGraph, or batch fetching (@BatchSize).",
                            "Always monitor generated SQL during development and load testing.", QuestionSource.LOCAL_TEMPLATE));
        }

        if (key.contains("java")) {
            return List.of(
                    new GeneratedQuestion(category, topic, companyName, difficulty,
                            prefix + "Explain the Java Memory Model: Stack vs Heap and how Garbage Collection works.",
                            null, null,
                            "The Stack holds per-thread method frames, local primitives, and references. The Heap stores shared objects and is reclaimed by GC generations (Eden/Survivor/Old) when objects become unreachable from GC roots.",
                            "Mentioning G1GC and memory leaks via static collections/unclosed resources demonstrates production awareness.", QuestionSource.LOCAL_TEMPLATE),
                    new GeneratedQuestion(category, topic, companyName, difficulty,
                            prefix + "Why should equals() and hashCode() always be overridden together?",
                            null, null,
                            "Hash-based collections (HashMap, HashSet) locate buckets using hashCode() and resolve equality using equals(). If two equal objects have different hash codes, lookups fail.",
                            "Contract: a.equals(b) == true MUST imply a.hashCode() == b.hashCode().", QuestionSource.LOCAL_TEMPLATE),
                    new GeneratedQuestion(category, topic, companyName, difficulty,
                            prefix + "What is the difference between checked and unchecked exceptions in Java?",
                            null, null,
                            "Checked exceptions (IOException, SQLException) are verified at compile time and must be caught or declared. Unchecked exceptions (NullPointerException, IllegalArgumentException) extend RuntimeException and indicate programming/domain errors.",
                            "In Spring Boot REST APIs, domain exceptions typically extend RuntimeException and map via @RestControllerAdvice.", QuestionSource.LOCAL_TEMPLATE));
        }

        if (key.contains("react")) {
            return List.of(
                    new GeneratedQuestion(category, topic, companyName, difficulty,
                            prefix + "Explain React reconciliation and why stable 'key' props matter in lists.",
                            null, null,
                            "React diffs the virtual DOM tree with the previous render. Stable unique keys let React match list items across re-renders instead of unnecessarily unmounting/remounting DOM nodes or mixing component state.",
                            "Avoid using array index as key when items can be reordered, inserted, or deleted.", QuestionSource.LOCAL_TEMPLATE),
                    new GeneratedQuestion(category, topic, companyName, difficulty,
                            prefix + "When should you use useMemo and useCallback?",
                            null, null,
                            "useMemo caches expensive derived calculations; useCallback memoizes function references passed to React.memo children or effect dependencies. Only apply when profiling shows wasted work.",
                            "Overusing memoization adds memory overhead and complexity with minimal benefit on cheap renders.", QuestionSource.LOCAL_TEMPLATE),
                    new GeneratedQuestion(category, topic, companyName, difficulty,
                            prefix + "How do you manage authentication state and protect routes in React?",
                            null, null,
                            "Store auth state in React Context, attach the Bearer token via an Axios request interceptor, handle 401 responses globally, and wrap private pages in a ProtectedRoute checking both auth and role.",
                            "Remember frontend route guards improve UX, while backend RBAC enforces actual security.", QuestionSource.LOCAL_TEMPLATE));
        }

        if (key.contains("sql") || key.contains("dbms")) {
            return List.of(
                    new GeneratedQuestion(category, topic, companyName, difficulty,
                            prefix + "Explain database indexing (B-Tree) and when an index can hurt write performance.",
                            null, null,
                            "B-Tree indexes keep sorted pointers to rows, turning O(n) scans into O(log n) lookups. Each INSERT/UPDATE/DELETE must maintain every index on the table, so over-indexing slows writes and uses extra disk/memory.",
                            "Index columns frequently used in WHERE, JOIN ON, and ORDER BY clauses.", QuestionSource.LOCAL_TEMPLATE),
                    new GeneratedQuestion(category, topic, companyName, difficulty,
                            prefix + "Compare INNER JOIN, LEFT JOIN, and self-joins with a practical example.",
                            null, null,
                            "INNER JOIN returns only matching rows from both tables; LEFT JOIN returns all left rows with NULLs when no right match exists; a self-join joins a table to itself (e.g., employee-to-manager hierarchies).",
                            "Always verify join cardinality to prevent accidental row multiplication.", QuestionSource.LOCAL_TEMPLATE),
                    new GeneratedQuestion(category, topic, companyName, difficulty,
                            prefix + "What is database normalization (1NF, 2NF, 3NF) and when would you denormalize?",
                            null, null,
                            "1NF removes repeating groups, 2NF removes partial dependencies on composite keys, and 3NF removes transitive dependencies. Strategic denormalization (or JSON columns) is used for read-heavy display payloads.",
                            "HireReady uses 3NF relational tables for filtering/matching and JSON columns for display-only resume sections.", QuestionSource.LOCAL_TEMPLATE));
        }

        if (key.contains("data structure") || key.contains("dsa")) {
            return List.of(
                    new GeneratedQuestion(category, topic, companyName, difficulty,
                            prefix + "Compare BFS and DFS traversal in graphs, including time/space complexity and use cases.",
                            null, null,
                            "Both run in O(V + E) time. BFS uses a queue and finds shortest paths in unweighted graphs; DFS uses a stack/recursion and suits cycle detection, topological sorting, and backtracking.",
                            "Always track visited nodes to avoid infinite loops in cyclic graphs.", QuestionSource.LOCAL_TEMPLATE),
                    new GeneratedQuestion(category, topic, companyName, difficulty,
                            prefix + "How does a Hash Table handle collisions and what is its amortized complexity?",
                            null, null,
                            "Common strategies are separate chaining (linked lists/balanced trees in buckets) and open addressing (linear/quadratic probing). With a good hash function and load-factor resizing, lookup/insert/delete are O(1) average.",
                            "Java 8 HashMap converts long chains into red-black trees (O(log n) worst case).", QuestionSource.LOCAL_TEMPLATE));
        }

        return List.of(
                new GeneratedQuestion(category, topic, companyName, difficulty,
                        prefix + "Explain the core design principles and common pitfalls when building production systems with " + topic + ".",
                        null, null,
                        "Highlight separation of concerns, clear contracts, input validation, error handling, automated tests, and performance/observability trade-offs specific to " + topic + ".",
                        "Anchor your explanation in a real project example you built or studied.", QuestionSource.LOCAL_TEMPLATE),
                new GeneratedQuestion(category, topic, companyName, difficulty,
                        prefix + "How do you debug a performance bottleneck or unexpected failure in a " + topic + " application?",
                        null, null,
                        "Reproduce reliably, isolate the failing layer using logs/metrics/traces, verify hypotheses with profiling or targeted tests, fix the root cause, and add a regression test.",
                        "Interviewers value systematic debugging over guessing.", QuestionSource.LOCAL_TEMPLATE),
                new GeneratedQuestion(category, topic, companyName, difficulty,
                        prefix + "Describe the key architectural concepts and best practices every engineer should know about " + topic + ".",
                        null, null,
                        "Focus on fundamentals, readability, modularity, security implications, and scalability trade-offs at " + difficulty.name() + " depth.",
                        "Compare alternatives objectively instead of stating a single universal answer.", QuestionSource.LOCAL_TEMPLATE));
    }
}
