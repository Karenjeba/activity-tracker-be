package com.sii.trainingtracker.client.impl;

import com.sii.trainingtracker.client.ChatAnswer;
import com.sii.trainingtracker.client.GradedAnswer;
import com.sii.trainingtracker.client.IngestionJobHandle;
import com.sii.trainingtracker.client.IngestionJobStatus;
import com.sii.trainingtracker.exception.PythonAiServiceException;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.IOException;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PythonAiServiceClientImplTest {

    private MockWebServer server;
    private PythonAiServiceClientImpl client;

    @BeforeEach
    void setUp() throws IOException {
        server = new MockWebServer();
        server.start();
        WebClient webClient = WebClient.builder().baseUrl(server.url("/").toString()).build();
        client = new PythonAiServiceClientImpl(webClient);
    }

    @AfterEach
    void tearDown() throws IOException {
        server.shutdown();
    }

    @Test
    void triggerIngestion_parsesJobHandle() throws InterruptedException {
        server.enqueue(new MockResponse()
                .setResponseCode(202)
                .setHeader("Content-Type", "application/json")
                .setBody("{\"jobId\":\"job-123\",\"status\":\"QUEUED\"}"));

        IngestionJobHandle handle = client.triggerIngestion(true, null, null, null, null, null);

        assertThat(handle.jobId()).isEqualTo("job-123");
        assertThat(handle.status()).isEqualTo("QUEUED");

        RecordedRequest request = server.takeRequest();
        assertThat(request.getPath()).isEqualTo("/ingest");
        assertThat(request.getMethod()).isEqualTo("POST");
        assertThat(request.getBody().readUtf8()).contains("\"forceReingest\":true");
    }

    @Test
    void triggerIngestion_includesFilenamesWhenProvided() throws InterruptedException {
        server.enqueue(new MockResponse()
                .setResponseCode(202)
                .setHeader("Content-Type", "application/json")
                .setBody("{\"jobId\":\"job-456\",\"status\":\"QUEUED\"}"));

        client.triggerIngestion(false, List.of("a.md", "b.pdf"), null, null, null, null);

        RecordedRequest request = server.takeRequest();
        assertThat(request.getBody().readUtf8()).contains("\"filenames\":[\"a.md\",\"b.pdf\"]");
    }

    @Test
    void triggerIngestion_omitsFilenamesWhenNullOrEmpty() throws InterruptedException {
        server.enqueue(new MockResponse()
                .setResponseCode(202)
                .setHeader("Content-Type", "application/json")
                .setBody("{\"jobId\":\"job-789\",\"status\":\"QUEUED\"}"));

        client.triggerIngestion(false, List.of(), null, null, null, null);

        RecordedRequest request = server.takeRequest();
        assertThat(request.getBody().readUtf8()).doesNotContain("filenames");
    }

    @Test
    void triggerIngestion_includesTeamAndCourseTitleWhenProvided() throws InterruptedException {
        server.enqueue(new MockResponse()
                .setResponseCode(202)
                .setHeader("Content-Type", "application/json")
                .setBody("{\"jobId\":\"job-999\",\"status\":\"QUEUED\"}"));

        client.triggerIngestion(false, null, "Airbus-IT", "Cloud Security Fundamentals", "admin", null);

        RecordedRequest request = server.takeRequest();
        String body = request.getBody().readUtf8();
        assertThat(body).contains("\"team\":\"Airbus-IT\"");
        assertThat(body).contains("\"courseTitle\":\"Cloud Security Fundamentals\"");
    }

    @Test
    void triggerIngestion_omitsTeamAndCourseTitleWhenBlank() throws InterruptedException {
        server.enqueue(new MockResponse()
                .setResponseCode(202)
                .setHeader("Content-Type", "application/json")
                .setBody("{\"jobId\":\"job-999\",\"status\":\"QUEUED\"}"));

        client.triggerIngestion(false, null, "", "", "", "");

        RecordedRequest request = server.takeRequest();
        String body = request.getBody().readUtf8();
        assertThat(body).doesNotContain("team");
        assertThat(body).doesNotContain("courseTitle");
        assertThat(body).doesNotContain("styleInstruction");
    }

    @Test
    void triggerIngestion_includesStyleInstructionWhenProvided() throws InterruptedException {
        server.enqueue(new MockResponse()
                .setResponseCode(202)
                .setHeader("Content-Type", "application/json")
                .setBody("{\"jobId\":\"job-999\",\"status\":\"QUEUED\"}"));

        client.triggerIngestion(false, null, null, null, null, "Match the tone of Acme Corp Onboarding");

        RecordedRequest request = server.takeRequest();
        String body = request.getBody().readUtf8();
        assertThat(body).contains("\"styleInstruction\":\"Match the tone of Acme Corp Onboarding\"");
    }

    @Test
    void getIngestionStatus_parsesFullStatus() throws InterruptedException {
        server.enqueue(new MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody("""
                        {
                          "jobId": "job-123",
                          "status": "COMPLETED",
                          "filesScanned": 3,
                          "filesSkipped": 1,
                          "chunksCreated": 10,
                          "lessonsGenerated": 8,
                          "modulesGenerated": 2,
                          "failures": [{"file": "bad.md", "error": "parse error"}],
                          "startedAt": "2026-07-08T10:00:00Z",
                          "finishedAt": "2026-07-08T10:05:00Z"
                        }
                        """));

        IngestionJobStatus status = client.getIngestionStatus("job-123");

        assertThat(status.jobId()).isEqualTo("job-123");
        assertThat(status.status()).isEqualTo("COMPLETED");
        assertThat(status.filesScanned()).isEqualTo(3);
        assertThat(status.chunksCreated()).isEqualTo(10);
        assertThat(status.failures()).hasSize(1);
        assertThat(status.failures().get(0).file()).isEqualTo("bad.md");

        RecordedRequest request = server.takeRequest();
        assertThat(request.getPath()).isEqualTo("/ingest/status/job-123");
        assertThat(request.getMethod()).isEqualTo("GET");
    }

    @Test
    void chat_parsesAnswerAndCitations() throws InterruptedException {
        server.enqueue(new MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody("""
                        {
                          "answer": "VPN requires manager approval.",
                          "grounded": true,
                          "citations": [{"sourceFileName": "policy.md", "heading": "VPN Access"}]
                        }
                        """));

        ChatAnswer answer = client.chat("What is required for VPN?", "lesson-1", 5);

        assertThat(answer.answer()).isEqualTo("VPN requires manager approval.");
        assertThat(answer.grounded()).isTrue();
        assertThat(answer.citations()).hasSize(1);
        assertThat(answer.citations().get(0).sourceFileName()).isEqualTo("policy.md");

        RecordedRequest request = server.takeRequest();
        assertThat(request.getPath()).isEqualTo("/chat");
        String body = request.getBody().readUtf8();
        assertThat(body).contains("\"question\":\"What is required for VPN?\"");
        assertThat(body).contains("\"lessonContextId\":\"lesson-1\"");
        assertThat(body).contains("\"topK\":5");
    }

    @Test
    void chat_omitsLessonContextIdWhenNull() throws InterruptedException {
        server.enqueue(new MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody("{\"answer\":\"...\",\"grounded\":false,\"citations\":[]}"));

        client.chat("standalone question", null, 5);

        RecordedRequest request = server.takeRequest();
        assertThat(request.getBody().readUtf8()).doesNotContain("lessonContextId");
    }

    @Test
    void triggerIngestion_serverError_throwsPythonAiServiceException() {
        server.enqueue(new MockResponse().setResponseCode(500).setBody("internal error"));

        assertThatThrownBy(() -> client.triggerIngestion(false, null, null, null, null, null))
                .isInstanceOf(PythonAiServiceException.class);
    }

    @Test
    void chat_serverUnreachable_throwsPythonAiServiceException() throws IOException {
        server.shutdown();

        assertThatThrownBy(() -> client.chat("question", null, 5))
                .isInstanceOf(PythonAiServiceException.class);
    }

    @Test
    void gradeAnswer_parsesResult() throws InterruptedException {
        server.enqueue(new MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody("{\"correct\":true,\"feedback\":\"Correctly identifies the rotation policy.\"}"));

        GradedAnswer graded = client.gradeAnswer(
                "Why rotate VPN credentials?", "Limits exposure window", "Because it reduces risk if leaked");

        assertThat(graded.correct()).isTrue();
        assertThat(graded.feedback()).isEqualTo("Correctly identifies the rotation policy.");

        RecordedRequest request = server.takeRequest();
        assertThat(request.getPath()).isEqualTo("/grade-answer");
        assertThat(request.getMethod()).isEqualTo("POST");
        String body = request.getBody().readUtf8();
        assertThat(body).contains("\"question\":\"Why rotate VPN credentials?\"");
        assertThat(body).contains("\"modelAnswer\":\"Limits exposure window\"");
        assertThat(body).contains("\"learnerAnswer\":\"Because it reduces risk if leaked\"");
    }

    @Test
    void gradeAnswer_serverUnreachable_throwsPythonAiServiceException() throws IOException {
        server.shutdown();

        assertThatThrownBy(() -> client.gradeAnswer("q", "model", "learner"))
                .isInstanceOf(PythonAiServiceException.class);
    }

    @Test
    void purgeSourceDocuments_parsesResultAndSendsIds() throws InterruptedException {
        server.enqueue(new MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody("{\"purged\":[\"doc-1\",\"doc-2\"]}"));

        List<String> purged = client.purgeSourceDocuments(List.of("doc-1", "doc-2"));

        assertThat(purged).containsExactly("doc-1", "doc-2");

        RecordedRequest request = server.takeRequest();
        assertThat(request.getPath()).isEqualTo("/documents/purge");
        assertThat(request.getMethod()).isEqualTo("POST");
        assertThat(request.getBody().readUtf8()).contains("\"sourceDocumentIds\":[\"doc-1\",\"doc-2\"]");
    }

    @Test
    void purgeSourceDocuments_emptyList_doesNotCallServer() {
        List<String> purged = client.purgeSourceDocuments(List.of());

        assertThat(purged).isEmpty();
        assertThat(server.getRequestCount()).isZero();
    }

    @Test
    void purgeSourceDocuments_serverError_throwsPythonAiServiceException() {
        server.enqueue(new MockResponse().setResponseCode(500).setBody("internal error"));

        assertThatThrownBy(() -> client.purgeSourceDocuments(List.of("doc-1")))
                .isInstanceOf(PythonAiServiceException.class);
    }
}
