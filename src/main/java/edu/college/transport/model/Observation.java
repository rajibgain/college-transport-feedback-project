package edu.college.transport.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Observation {
    private LocalDate observationDate;
    private String busNumber;
    private String routeCode;
    private String routeName;
    private String stopName;
    private LocalTime scheduledTime;
    private LocalTime actualTime;
    private long delayMinutes;

    public LocalDate getObservationDate() { return observationDate; }
    public void setObservationDate(LocalDate observationDate) { this.observationDate = observationDate; }
    public String getBusNumber() { return busNumber; }
    public void setBusNumber(String busNumber) { this.busNumber = busNumber; }
    public String getRouteCode() { return routeCode; }
    public void setRouteCode(String routeCode) { this.routeCode = routeCode; }
    public String getRouteName() { return routeName; }
    public void setRouteName(String routeName) { this.routeName = routeName; }
    public String getStopName() { return stopName; }
    public void setStopName(String stopName) { this.stopName = stopName; }
    public LocalTime getScheduledTime() { return scheduledTime; }
    public void setScheduledTime(LocalTime scheduledTime) { this.scheduledTime = scheduledTime; }
    public LocalTime getActualTime() { return actualTime; }
    public void setActualTime(LocalTime actualTime) { this.actualTime = actualTime; }
    public long getDelayMinutes() { return delayMinutes; }
    public void setDelayMinutes(long delayMinutes) { this.delayMinutes = delayMinutes; }
}
