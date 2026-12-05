package edu.college.transport.model;

public class RouteReport {
    private String routeCode;
    private String routeName;
    private int observationCount;
    private int delayedCount;
    private double averageDelayMinutes;
    private double onTimeRate;
    private boolean frequentlyDelayed;

    public String getRouteCode() { return routeCode; }
    public void setRouteCode(String routeCode) { this.routeCode = routeCode; }
    public String getRouteName() { return routeName; }
    public void setRouteName(String routeName) { this.routeName = routeName; }
    public int getObservationCount() { return observationCount; }
    public void setObservationCount(int observationCount) { this.observationCount = observationCount; }
    public int getDelayedCount() { return delayedCount; }
    public void setDelayedCount(int delayedCount) { this.delayedCount = delayedCount; }
    public double getAverageDelayMinutes() { return averageDelayMinutes; }
    public void setAverageDelayMinutes(double averageDelayMinutes) { this.averageDelayMinutes = averageDelayMinutes; }
    public double getOnTimeRate() { return onTimeRate; }
    public void setOnTimeRate(double onTimeRate) { this.onTimeRate = onTimeRate; }
    public boolean isFrequentlyDelayed() { return frequentlyDelayed; }
    public void setFrequentlyDelayed(boolean frequentlyDelayed) { this.frequentlyDelayed = frequentlyDelayed; }
}
