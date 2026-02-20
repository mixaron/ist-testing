package ru.ryabchuk.blogapi.blog.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ryabchuk.blogapi.blog.domain.Blog;
import ru.ryabchuk.blogapi.blog.dto.BlogResponse;
import ru.ryabchuk.blogapi.blog.dto.CommentResponse;
import ru.ryabchuk.blogapi.blog.dto.BlogRequest;
import ru.ryabchuk.blogapi.blog.domain.BlogNotFoundException;
import ru.ryabchuk.blogapi.blog.repository.BlogRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class BlogService {

    private final BlogRepository blogRepository;

    public BlogResponse createBlog(BlogRequest request) {
        Blog blog = Blog.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .build();

        Blog saved = blogRepository.save(blog);

        return BlogResponse.builder()
                .id(saved.getId())
                .title(saved.getTitle())
                .description(saved.getDescription())
                .build();
    }

    @Transactional(readOnly = true)
    public List<BlogResponse> getAllBlogs() {
        List<Blog> blogs = blogRepository.findAll();

        return blogs.stream().map(b -> BlogResponse.builder()
                .id(b.getId())
                .title(b.getTitle())
                .description(b.getDescription()).build()
        ).toList();
    }

    @Transactional(readOnly = true)
    public BlogResponse getBlogById(Long id) {
        Blog blog = blogRepository.findByIdWithComments(id)
                .orElseThrow(() -> new BlogNotFoundException(id));

        List<CommentResponse> comments = blog.getComments().stream().map(c -> CommentResponse.builder()
                .id(c.getId())
                .content(c.getContent())
                .authorName(c.getAuthorName())
                .build()).toList();

        return BlogResponse.builder()
                .id(blog.getId())
                .title(blog.getTitle())
                .description(blog.getDescription())
                .comments(comments)
                .build();
    }

    public BlogResponse updateBlog(Long id, BlogRequest request) {
        Blog blog = blogRepository.findById(id)
                .orElseThrow(() -> new BlogNotFoundException(id));

        blog.setTitle(request.getTitle());
        blog.setDescription(request.getDescription());

        return BlogResponse.builder()
                .id(blog.getId())
                .title(blog.getTitle())
                .description(blog.getDescription())
                .build();
    }

    public void deleteBlog(Long id) {
        Blog blog = blogRepository.findById(id)
                .orElseThrow(() -> new BlogNotFoundException(id));

        blogRepository.delete(blog);
    }
}
