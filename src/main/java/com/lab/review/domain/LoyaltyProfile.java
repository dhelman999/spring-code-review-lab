package com.lab.review.domain;

import java.util.List;

public class LoyaltyProfile {

    private final Long customerId;
    private final int points;
    private final List<String> perks;

    private LoyaltyProfile(Long customerId, int points, List<String> perks) {
        this.customerId = customerId;
        this.points = points;
        this.perks = perks;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public int getPoints() {
        return points;
    }

    public List<String> getPerks() {
        return perks;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long customerId;
        private int points;
        private List<String> perks;

        public Builder withCustomerId(Long customerId) {
            this.customerId = customerId;
            return this;
        }

        public Builder withPoints(int points) {
            this.points = points;
            return this;
        }

        public Builder withPerks(List<String> perks) {
            this.perks = perks;
            return this;
        }

        public LoyaltyProfile build() {
            return new LoyaltyProfile(customerId, points, perks);
        }
    }
}
