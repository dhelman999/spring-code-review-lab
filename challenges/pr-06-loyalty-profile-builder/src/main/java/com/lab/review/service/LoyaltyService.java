package com.lab.review.service;

import com.lab.review.domain.LoyaltyProfile;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class LoyaltyService {

    private static final List<String> BASE_PERKS = List.of("free-shipping");
    private static final int PRIORITY_SUPPORT_THRESHOLD = 1000;

    public List<LoyaltyProfile> buildProfiles(List<Long> customerIds, List<Integer> pointsByCustomer) {
        List<LoyaltyProfile> profiles = new ArrayList<>();
        LoyaltyProfile.Builder builder = LoyaltyProfile.builder();
        List<String> perks = new ArrayList<>(BASE_PERKS);

        for (int i = 0; i < customerIds.size(); i++) {
            int points = pointsByCustomer.get(i);
            if (points >= PRIORITY_SUPPORT_THRESHOLD) {
                perks.add("priority-support");
            }

            LoyaltyProfile profile = builder
                    .withCustomerId(customerIds.get(i))
                    .withPoints(points)
                    .withPerks(perks)
                    .build();
            profiles.add(profile);
        }

        return profiles;
    }
}
