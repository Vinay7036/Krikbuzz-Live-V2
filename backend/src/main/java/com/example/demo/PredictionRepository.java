
package com.example.demo;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PredictionRepository
        extends JpaRepository<Prediction, Long> {

    Optional<Prediction> findByMatchIdAndUserIdAndInningsAndOverNumber(
            Long matchId,
            Long userId,
            Integer innings,
            Integer overNumber
    );

    List<Prediction> findByMatchId(Long matchId);

    List<Prediction> findByMatchIdAndInningsAndOverNumber(
            Long matchId,
            Integer innings,
            Integer overNumber
    );

    List<Prediction> findByMatchIdAndUserId(
            Long matchId,
            Long userId
    );
}
