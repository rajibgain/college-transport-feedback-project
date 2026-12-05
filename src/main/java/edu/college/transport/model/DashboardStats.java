package edu.college.transport.model;

public class DashboardStats {
    private int routeCount;
    private int busCount;
    private int observationCount;
    private int lateCount;
    private double averageDelayMinutes;
    private int feedbackCount;

    public int getRouteCount() { return routeCount; }
    public void setRouteCount(int routeCount) { this.routeCount = routeCount; }
    public int getBusCount() { return busCount; }
    public void setBusCount(int busCount) { this.busCount = busCount; }
    public int getObservationCount() { return observationCount; }
    public void setObservationCount(int observationCount) { this.observationCount = observationCount; }
    public int getLateCount() { return lateCount; }
    public void setLateCount(int lateCount) { this.lateCount = lateCount; }
    public double getAverageDelayMinutes() { return averageDelayMinutes; }
    public void setAverageDelayMinutes(double averageDelayMinutes) { this.averageDelayMinutes = averageDelayMinutes; }
    public int getFeedbackCount() { return feedbackCount; }
    public void setFeedbackCount(int feedbackCount) { this.feedbackCount = feedbackCount; }
}
