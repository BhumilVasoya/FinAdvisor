package com.example.FinAdvisor.service;

import com.example.FinAdvisor.dto.ai.DateRange;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class DateResolverService {

    public DateRange resolve(String period) {

        if (period == null) return null;

        String value = period.toLowerCase().trim();

        LocalDate now = LocalDate.now();

        switch (value) {

            case "this month":
                return new DateRange(
                        now.withDayOfMonth(1),
                        now.withDayOfMonth(now.lengthOfMonth())
                );

            case "last month":
                LocalDate lastMonth = now.minusMonths(1);
                return new DateRange(
                        lastMonth.withDayOfMonth(1),
                        lastMonth.withDayOfMonth(lastMonth.lengthOfMonth())
                );

            case "this year":
                return new DateRange(
                        now.withDayOfYear(1),
                        now.withDayOfYear(now.lengthOfYear())
                );

            default:
                return null;
        }
    }

}

