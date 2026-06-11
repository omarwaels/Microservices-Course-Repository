package com.ecommerce.recommendation.web;

import com.ecommerce.recommendation.api.RecommendationExternalAPI;
import com.ecommerce.recommendation.api.RecommendedProductDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
@RequiredArgsConstructor
public class RecommendationController {

    // Inject through the public API interface, not the internal service class
    private final RecommendationExternalAPI recommendationExternalAPI;

    @GetMapping("/{userId}")
    public List<RecommendedProductDTO> getRecommendations(@PathVariable String userId) {
        return recommendationExternalAPI.getRecommendations(userId);
    }
}
