package com.lab.review.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.lab.review.domain.LoyaltyProfile;
import java.util.List;
import org.junit.jupiter.api.Test;

class LoyaltyServiceTest {

    private final LoyaltyService loyaltyService = new LoyaltyService();

    @Test
    void buildsProfileForHighPointsCustomer() {
        List<LoyaltyProfile> profiles = loyaltyService.buildProfiles(
                List.of(1L, 2L),
                List.of(200, 1200));

        LoyaltyProfile highPointsProfile = profiles.get(1);
        assertEquals(1200, highPointsProfile.getPoints());
        assertTrue(highPointsProfile.getPerks().contains("priority-support"));
    }
}
