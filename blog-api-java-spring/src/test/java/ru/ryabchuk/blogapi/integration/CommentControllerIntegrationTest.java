package ru.ryabchuk.blogapi.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;
import ru.ryabchuk.blogapi.blog.dto.BlogRequest;
import ru.ryabchuk.blogapi.blog.dto.BlogResponse;
import ru.ryabchuk.blogapi.blog.dto.CommentRequest;
import ru.ryabchuk.blogapi.blog.dto.CommentResponse;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CommentControllerIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    private Long createTestBlogAndGetId() {
        BlogRequest blogReq = new BlogRequest();
        blogReq.setTitle("Тестовый блог для комментариев");
        blogReq.setDescription("Описание тестового блога");

        ResponseEntity<BlogResponse> response = restTemplate.postForEntity(
                "/api/v1/blogs",
                blogReq,
                BlogResponse.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isNotNull();

        return response.getBody().getId();
    }

    @Test
    void testCreateComment_Success() {
        Long blogId = createTestBlogAndGetId();

        CommentRequest commentReq = new CommentRequest();
        commentReq.setContent("Это очень полезный пост, спасибо!");
        commentReq.setAuthorName("Алексей");

        ResponseEntity<CommentResponse> response = restTemplate.postForEntity(
                "/api/v1/comments/blogs/" + blogId,
                commentReq,
                CommentResponse.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();

        CommentResponse created = response.getBody();
        assertThat(created.getId()).isNotNull();
        assertThat(created.getContent()).isEqualTo("Это очень полезный пост, спасибо!");
        assertThat(created.getAuthorName()).isEqualTo("Алексей");
    }

    @Test
    void testGetCommentById_Success() {
        Long blogId = createTestBlogAndGetId();

        CommentRequest req = new CommentRequest();
        req.setContent("Комментарий для получения");
        req.setAuthorName("Мария");

        Long commentId = restTemplate.postForEntity(
                "/api/v1/comments/blogs/" + blogId,
                req,
                CommentResponse.class
        ).getBody().getId();

        ResponseEntity<CommentResponse> response = restTemplate.getForEntity(
                "/api/v1/comments/" + commentId,
                CommentResponse.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getContent()).isEqualTo("Комментарий для получения");
        assertThat(response.getBody().getAuthorName()).isEqualTo("Мария");
    }

    @Test
    void testUpdateComment_Success() {
        Long blogId = createTestBlogAndGetId();

        CommentRequest createReq = new CommentRequest();
        createReq.setContent("Старый текст");
        createReq.setAuthorName("Павел");

        CommentResponse created = restTemplate.postForEntity(
                "/api/v1/comments/blogs/" + blogId,
                createReq,
                CommentResponse.class
        ).getBody();

        CommentRequest updateReq = new CommentRequest();
        updateReq.setContent("Новый улучшенный текст");
        updateReq.setAuthorName("Павел (обновлено)");

        HttpEntity<CommentRequest> entity = new HttpEntity<>(updateReq);

        ResponseEntity<CommentResponse> response = restTemplate.exchange(
                "/api/v1/comments/" + created.getId(),
                HttpMethod.PUT,
                entity,
                CommentResponse.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();

        CommentResponse updated = response.getBody();
        assertThat(updated.getContent()).isEqualTo("Новый улучшенный текст");
        assertThat(updated.getAuthorName()).isEqualTo("Павел (обновлено)");
    }

    @Test
    void testDeleteComment_Success() {
        Long blogId = createTestBlogAndGetId();

        CommentRequest req = new CommentRequest();
        req.setContent("Буду удалён");
        req.setAuthorName("Удаляющий");

        Long commentId = restTemplate.postForEntity(
                "/api/v1/comments/blogs/" + blogId,
                req,
                CommentResponse.class
        ).getBody().getId();

        ResponseEntity<Void> deleteResponse = restTemplate.exchange(
                "/api/v1/comments/" + commentId,
                HttpMethod.DELETE,
                null,
                Void.class
        );

        assertThat(deleteResponse.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }
}