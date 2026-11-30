package com.example.terratrack;

import java.time.LocalDate;

public record Plant(int id, int userId, String careId, String nickname,
                    String placement, String lightExposure, LocalDate dateAdded,
                    String notes, String photoPath) {
}
