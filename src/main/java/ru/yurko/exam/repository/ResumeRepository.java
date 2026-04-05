package ru.yurko.exam.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.yurko.exam.model.Resume;
import java.util.List;
import java.util.Optional;

public interface ResumeRepository extends JpaRepository<Resume, Long> {
    @Query("SELECT r FROM Resume r JOIN FETCH r.user WHERE r.user.username = :username ORDER BY r.createdAt DESC")
    List<Resume> findByUserUsernameOrderByCreatedAtDesc(@Param("username") String username);

    @Query("SELECT r FROM Resume r JOIN FETCH r.user WHERE r.id = :id AND r.user.username = :username")
    Optional<Resume> findByIdAndUserUsername(@Param("id") Long id, @Param("username") String username);

    @Query("SELECT r FROM Resume r JOIN FETCH r.user WHERE r.id = :id")
    Optional<Resume> findByIdWithUser(@Param("id") Long id);
}
