package edu.college.transport.model;

public class Route {
    private int id;
    private String code;
    private String name;
    private String origin;
    private String destination;
    private boolean active;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getOrigin() { return origin; }
    public void setOrigin(String origin) { this.origin = origin; }
    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
