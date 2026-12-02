package com.terratrack.model;
import java.time.LocalDateTime;

// Represents a plant care recommendation.
public record CareRecommendation(String message,LocalDateTime generatedAt){
    public String getMessage(){
        return message;
    }
}