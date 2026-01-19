package com.apitesting.framework.testkit;

import com.apitesting.framework.domain.ErrorResponse;
import com.apitesting.framework.domain.post.Post;
import com.apitesting.framework.domain.member.Member;
import com.apitesting.framework.domain.member.MemberStatus;
import com.apitesting.framework.domain.space.Space;
import com.apitesting.framework.domain.space.SpaceVisibility;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * In-JVM stub of a community-platform API surface so the framework is self-contained.
 * This is intentionally small: enough to demonstrate client abstractions + scenario tests.
 */
public final class PlatformStubServer {
    private final ObjectMapper mapper = new ObjectMapper();
    private final ConcurrentHashMap<String, Member> members = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Space> spaces = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Post> posts = new ConcurrentHashMap<>();

    private HttpServer server;
    private ExecutorService executor;
    private int port;

    public void start() {
        try {
            server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to start stub server", e);
        }
        executor = Executors.newFixedThreadPool(4);
        server.setExecutor(executor);
        server.createContext("/api/v1/members", this::handleMembers);
        server.createContext("/api/v1/members/", this::handleMemberById);
        server.createContext("/api/v1/spaces", this::handleSpaces);
        server.createContext("/api/v1/spaces/", this::handleSpaceRoutes);
        server.createContext("/api/v1/posts/", this::handlePostById);
        server.start();
        port = server.getAddress().getPort();
    }

    public String baseUrl() {
        return "http://localhost:" + port;
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
        }
        if (executor != null) {
            executor.shutdownNow();
        }
    }

    private void handleMembers(HttpExchange ex) throws IOException {
        switch (ex.getRequestMethod()) {
            case "GET":
                writeJson(ex, 200, new ArrayList<>(members.values()));
                return;
            case "POST":
                Map<String, Object> body = readJsonMap(ex);
                String name = string(body.get("name"));
                String email = string(body.get("email"));
                if (isBlank(name) || isBlank(email) || !email.contains("@")) {
                    writeError(ex, 400, "VALIDATION_ERROR", "name and valid email are required");
                    return;
                }
                Member m = new Member();
                m.setId(UUID.randomUUID().toString());
                m.setName(name);
                m.setEmail(email);
                m.setStatus(MemberStatus.INVITED);
                String now = Instant.now().toString();
                m.setCreatedAt(now);
                m.setUpdatedAt(now);
                members.put(m.getId(), m);
                writeJson(ex, 201, m);
                return;
            default:
                writeEmpty(ex, 405);
        }
    }

    private void handleMemberById(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        String id = path.substring("/api/v1/members/".length());
        if (isBlank(id)) {
            writeEmpty(ex, 404);
            return;
        }

        Member existing = members.get(id);
        if (existing == null) {
            writeError(ex, 404, "NOT_FOUND", "member not found");
            return;
        }

        switch (ex.getRequestMethod()) {
            case "GET":
                writeJson(ex, 200, existing);
                return;
            case "PUT":
                Map<String, Object> body = readJsonMap(ex);
                String name = string(body.get("name"));
                String status = string(body.get("status"));
                if (!isBlank(name)) {
                    existing.setName(name);
                }
                if (!isBlank(status)) {
                    try {
                        existing.setStatus(MemberStatus.valueOf(status));
                    } catch (IllegalArgumentException e) {
                        writeError(ex, 400, "VALIDATION_ERROR", "invalid status");
                        return;
                    }
                }
                existing.setUpdatedAt(Instant.now().toString());
                writeJson(ex, 200, existing);
                return;
            case "DELETE":
                members.remove(id);
                writeEmpty(ex, 204);
                return;
            default:
                writeEmpty(ex, 405);
        }
    }

    private void handleSpaces(HttpExchange ex) throws IOException {
        switch (ex.getRequestMethod()) {
            case "GET":
                writeJson(ex, 200, new ArrayList<>(spaces.values()));
                return;
            case "POST":
                Map<String, Object> body = readJsonMap(ex);
                String name = string(body.get("name"));
                String visibility = string(body.get("visibility"));
                if (isBlank(name)) {
                    writeError(ex, 400, "VALIDATION_ERROR", "space name is required");
                    return;
                }
                Space s = new Space();
                s.setId(UUID.randomUUID().toString());
                s.setName(name);
                s.setVisibility(parseVisibilityOrDefault(visibility));
                String now = Instant.now().toString();
                s.setCreatedAt(now);
                s.setUpdatedAt(now);
                spaces.put(s.getId(), s);
                writeJson(ex, 201, s);
                return;
            default:
                writeEmpty(ex, 405);
        }
    }

    /** Handles /spaces/{spaceId} and /spaces/{spaceId}/posts */
    private void handleSpaceRoutes(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        String tail = path.substring("/api/v1/spaces/".length());
        if (isBlank(tail)) {
            writeEmpty(ex, 404);
            return;
        }

        // /{id}/posts
        if (tail.contains("/")) {
            String[] parts = tail.split("/", 2);
            String spaceId = parts[0];
            String rest = parts.length > 1 ? parts[1] : "";
            if ("posts".equals(rest)) {
                handlePostsForSpace(ex, spaceId);
                return;
            }
            writeEmpty(ex, 404);
            return;
        }

        String spaceId = tail;
        Space space = spaces.get(spaceId);
        if (space == null) {
            writeError(ex, 404, "NOT_FOUND", "space not found");
            return;
        }

        switch (ex.getRequestMethod()) {
            case "GET":
                writeJson(ex, 200, space);
                return;
            default:
                writeEmpty(ex, 405);
        }
    }

    private void handlePostsForSpace(HttpExchange ex, String spaceId) throws IOException {
        Space space = spaces.get(spaceId);
        if (space == null) {
            writeError(ex, 404, "NOT_FOUND", "space not found");
            return;
        }

        switch (ex.getRequestMethod()) {
            case "GET":
                List<Post> inSpace = new ArrayList<>();
                for (Post p : posts.values()) {
                    if (spaceId.equals(p.getSpaceId())) {
                        inSpace.add(p);
                    }
                }
                writeJson(ex, 200, inSpace);
                return;
            case "POST":
                Map<String, Object> body = readJsonMap(ex);
                String authorId = string(body.get("authorMemberId"));
                String title = string(body.get("title"));
                String postBody = string(body.get("body"));
                if (isBlank(authorId) || isBlank(title)) {
                    writeError(ex, 400, "VALIDATION_ERROR", "authorMemberId and title are required");
                    return;
                }
                if (!members.containsKey(authorId)) {
                    writeError(ex, 400, "RELATIONSHIP_ERROR", "author member does not exist");
                    return;
                }
                Post p = new Post();
                p.setId(UUID.randomUUID().toString());
                p.setSpaceId(spaceId);
                p.setAuthorMemberId(authorId);
                p.setTitle(title);
                p.setBody(isBlank(postBody) ? "" : postBody);
                String now = Instant.now().toString();
                p.setCreatedAt(now);
                p.setUpdatedAt(now);
                posts.put(p.getId(), p);
                writeJson(ex, 201, p);
                return;
            default:
                writeEmpty(ex, 405);
        }
    }

    private void handlePostById(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        String postId = path.substring("/api/v1/posts/".length());
        if (isBlank(postId)) {
            writeEmpty(ex, 404);
            return;
        }
        Post p = posts.get(postId);
        if (p == null) {
            writeError(ex, 404, "NOT_FOUND", "post not found");
            return;
        }
        switch (ex.getRequestMethod()) {
            case "GET":
                writeJson(ex, 200, p);
                return;
            default:
                writeEmpty(ex, 405);
        }
    }

    private Map<String, Object> readJsonMap(HttpExchange ex) throws IOException {
        String raw = readBody(ex.getRequestBody());
        if (isBlank(raw)) {
            return new ConcurrentHashMap<>();
        }
        return mapper.readValue(raw, new TypeReference<Map<String, Object>>() {});
    }

    private void writeError(HttpExchange ex, int status, String code, String message) throws IOException {
        ErrorResponse payload = new ErrorResponse();
        ErrorResponse.Error err = new ErrorResponse.Error();
        err.setCode(code);
        err.setMessage(message);
        payload.setError(err);
        writeJson(ex, status, payload);
    }

    private void writeJson(HttpExchange ex, int status, Object payload) throws IOException {
        byte[] bytes = mapper.writeValueAsBytes(payload);
        Headers h = ex.getResponseHeaders();
        h.set("Content-Type", "application/json");
        ex.sendResponseHeaders(status, bytes.length);
        ex.getResponseBody().write(bytes);
        ex.close();
    }

    private void writeEmpty(HttpExchange ex, int status) throws IOException {
        ex.sendResponseHeaders(status, -1);
        ex.close();
    }

    private static String readBody(InputStream is) throws IOException {
        if (is == null) return "";
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buf = new byte[1024];
        int r;
        while ((r = is.read(buf)) != -1) {
            baos.write(buf, 0, r);
        }
        return new String(baos.toByteArray(), StandardCharsets.UTF_8);
    }

    private static String string(Object o) {
        return o == null ? null : String.valueOf(o);
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private static SpaceVisibility parseVisibilityOrDefault(String raw) {
        if (isBlank(raw)) return SpaceVisibility.PRIVATE;
        try {
            return SpaceVisibility.valueOf(raw);
        } catch (IllegalArgumentException e) {
            return SpaceVisibility.PRIVATE;
        }
    }
}
