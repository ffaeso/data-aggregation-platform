package com.fd.backend.dto;

/**
 * @param newUsers   is the number of new users
 * @param totalUsers is the total cumulative users
 * @param date       is the date as a string format
 */
public record GoogleAnalyticsMetricDto(Integer newUsers, Integer totalUsers, String date) {
}
