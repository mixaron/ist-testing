package ru.ryabchuk.blogapi.blog.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.ryabchuk.blogapi.blog.domain.Comment;

public interface CommentRepository extends JpaRepository<Comment, Long> {
}
