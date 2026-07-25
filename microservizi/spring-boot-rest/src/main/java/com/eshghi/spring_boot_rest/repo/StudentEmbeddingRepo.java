package com.eshghi.spring_boot_rest.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.eshghi.spring_boot_rest.model.StudentEmbedding;

public interface StudentEmbeddingRepo extends JpaRepository<StudentEmbedding, Integer> {

    /**
     * Top-K nearest neighbors con distanza coseno pgvector ({@code <=>}).
     * {@code queryVector} è il letterale pgvector, es. {@code [0.1,0.2,...]}.
     */
    @Query(value = """
            SELECT se.roll_no
            FROM student_embedding se
            ORDER BY se.embedding <=> CAST(:queryVector AS vector)
            LIMIT :topK
            """, nativeQuery = true)
    List<Integer> findNearestRollNos(
            @Param("queryVector") String queryVector,
            @Param("topK") int topK);
}
