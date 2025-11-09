package lv.adaptivemedia.sct.utils;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Set;

@Component
public class ValidationUtils {
    private static final Set<String> VALID_LANDING_CODES = Set.of("ABB", "TBS", "EKW");

    public void validateLandingPageCode(String code) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Landing page code cannot be empty");
        }
        if (!VALID_LANDING_CODES.contains(code.toUpperCase())) {
            throw new IllegalArgumentException(
                    "Invalid landing page code: " + code + ". Valid codes are: ABB, TBS, EKW");
        }
    }

    public void validateDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Start date and end date are required");
        }
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date must be before or equal to end date");
        }
        if (startDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Start date cannot be in the future");
        }
    }
}
