package com.seksef.pgsbackend.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class StatsResponse {
    private long totalUsers;
    private long totalStudents;
    private long totalCompanies;
    private long totalSupervisors;
    private long totalOffers;
    private long activeOffers;
    private long totalApplications;
    private long pendingApplications;
    private long acceptedApplications;
    private long rejectedApplications;
    private long totalInternships;
    private long ongoingInternships;
    private long completedInternships;
}
