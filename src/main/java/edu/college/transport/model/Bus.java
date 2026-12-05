package edu.college.transport.model;

public class Bus {
    private int id;
    private String registrationNumber;
    private int capacity;
    private int routeId;
    private String routeName;
    private boolean active;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getRegistrationNumber() { return registrationNumber; }
    public void setRegistrationNumber(String registrationNumber) { this.registrationNumber = registrationNumber; }
    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    public int getRouteId() { return routeId; }
    public void setRouteId(int routeId) { this.routeId = routeId; }
    public String getRouteName() { return routeName; }
    public void setRouteName(String routeName) { this.routeName = routeName; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
