package com.ecommerce.recommendation.controller;

import com.ecommerce.recommendation.dto.ProductDTO;
import com.ecommerce.recommendation.service.RecommendationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
@RequiredArgsConstructor
public class RecommendationController {
    private final RecommendationService recommendationService;

    @GetMapping
    public List<ProductDTO> getRecommendations() {
        return recommendationService.getRecommendations();
    }
}
