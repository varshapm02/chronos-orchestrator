package com.varsha.chronos_orchestrator.util;

import java.time.LocalDateTime;

public class RecurrenceUtil {

    public static LocalDateTime calculateNextRun(
            String recurrence,
            LocalDateTime current
    ) {

        if (recurrence == null) {
            return null;
        }

        return switch (recurrence.toUpperCase()) {

            case "HOURLY" ->
                    current.plusHours(1);

            case "DAILY" ->
                    current.plusDays(1);

            case "WEEKLY" ->
                    current.plusWeeks(1);

            default ->
                    null;
        };
    }
}
