package ru.ryabchuk.blogapi.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import ru.ryabchuk.blogapi.blog.dto.BlogRequest;
import ru.ryabchuk.blogapi.blog.dto.BlogResponse;
import ru.ryabchuk.blogapi.blog.dto.CommentRequest;
import ru.ryabchuk.blogapi.blog.dto.CommentResponse;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class BlogControllerIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void testCreateBlog() {
        BlogRequest request = new BlogRequest();
        request.setTitle("Тест блог");
        request.setDescription("Описание");

        ResponseEntity<BlogResponse> response = restTemplate.postForEntity(
                "/api/v1/blogs", request, BlogResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody().getId()).isNotNull();
        assertThat(response.getBody().getTitle()).isEqualTo("Тест блог");
    }

    @Test
    void testGetAllBlogs() {
        ResponseEntity<BlogResponse[]> response = restTemplate.getForEntity(
                "/api/v1/blogs", BlogResponse[].class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
    }

    @Test
    void testCreateComment() {
        BlogRequest blogReq = new BlogRequest();
        blogReq.setTitle("Блог для комментария");
        blogReq.setDescription("Описание");

        BlogResponse blog = restTemplate.postForEntity("/api/v1/blogs", blogReq, BlogResponse.class).getBody();

        CommentRequest commentReq = new CommentRequest();
        commentReq.setContent("Отличный пост");
        commentReq.setAuthorName("Иван");

        ResponseEntity<CommentResponse> commentResp = restTemplate.postForEntity(
                "/api/v1/comments/blogs/" + blog.getId(),
                commentReq,
                CommentResponse.class
        );

        assertThat(commentResp.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(commentResp.getBody().getContent()).isEqualTo("Отличный пост");
    }

    @Test
    void testUpdateBlog() {
        BlogRequest blogReq = new BlogRequest();
        blogReq.setTitle("Исходный блог");
        blogReq.setDescription("Описание");
        BlogResponse blog = restTemplate.postForEntity("/api/v1/blogs", blogReq, BlogResponse.class).getBody();

        BlogRequest updateReq = new BlogRequest();
        updateReq.setTitle("Обновлённый блог");
        updateReq.setDescription("Новое описание");

        HttpEntity<BlogRequest> entity = new HttpEntity<>(updateReq);
        ResponseEntity<BlogResponse> response = restTemplate.exchange(
                "/api/v1/blogs/" + blog.getId(),
                HttpMethod.PUT,
                entity,
                BlogResponse.class
        );

        assertThat(response.getBody().getTitle()).isEqualTo("Обновлённый блог");
    }

    @Test
    void testDeleteBlog() {
        BlogRequest blogReq = new BlogRequest();
        blogReq.setTitle("Блог для удаления");
        blogReq.setDescription("Описание");

        BlogResponse blog = restTemplate.postForEntity("/api/v1/blogs", blogReq, BlogResponse.class).getBody();

        ResponseEntity<Void> response = restTemplate.exchange(
                "/api/v1/blogs/" + blog.getId(),
                HttpMethod.DELETE,
                null,
                Void.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }
}