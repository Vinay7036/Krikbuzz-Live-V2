
package com.example.demo;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BallRepository extends JpaRepository<Ball, Long> {

    List<Ball> findByMatchIdAndSeqGreaterThanOrderBySeqAsc(
            Long matchId,
            Integer seq
    );

    List<Ball> findByMatchIdOrderBySeqAsc(Long matchId);

    List<Ball> findByMatchIdAndInningsOrderBySeqAsc(
            Long matchId,
            Integer innings
    );
}
