package labsphere.service;

import labsphere.dao.AnalyticsDAO;

public class AnalyticsService {
    private final AnalyticsDAO analyticsDAO;

    public AnalyticsService() {
        this.analyticsDAO = new AnalyticsDAO();
    }

    public int getTotalPatients() {
        return analyticsDAO.getTotalPatients();
    }

    public int getTotalTests() {
        return analyticsDAO.getTotalTests();
    }

    public int getTotalSamples() {
        return analyticsDAO.getTotalSamples();
    }

    public int getCompletedSamples() {
        return analyticsDAO.getCompletedSamples();
    }

    public int getFlaggedResultsCount() {
        return analyticsDAO.getFlaggedResultsCount();
    }
}
