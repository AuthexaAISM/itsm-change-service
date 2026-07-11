package com.itsm.change.service;

import com.itsm.change.domain.ChangeRecord;
import org.springframework.stereotype.Service;

@Service
public class RiskScoringService {

    /**
     * Calculates a risk score based on the change type, impact, and urgency.
     * In the future, this will be powered by AI analyzing blast radius.
     */
    public int calculateRiskScore(ChangeRecord record) {
        int baseScore = 0;
        
        if (record.getType() != null) {
            switch (record.getType()) {
                case EMERGENCY: baseScore += 50; break;
                case NORMAL: baseScore += 30; break;
                case STANDARD: baseScore += 10; break;
            }
        }

        if ("HIGH".equalsIgnoreCase(record.getImpactLevel())) baseScore += 25;
        else if ("MEDIUM".equalsIgnoreCase(record.getImpactLevel())) baseScore += 15;
        else baseScore += 5;

        if ("HIGH".equalsIgnoreCase(record.getUrgency())) baseScore += 25;
        else if ("MEDIUM".equalsIgnoreCase(record.getUrgency())) baseScore += 15;
        else baseScore += 5;

        return Math.min(baseScore, 100);
    }
}
