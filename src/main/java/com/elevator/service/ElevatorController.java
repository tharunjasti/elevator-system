package com.elevator.service;

import com.elevator.model.*;
import com.elevator.scheduler.ElevatorScheduler;
import com.elevator.scheduler.NearestCarScheduler;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Main Elevator Controller - Singleton pattern.
 * Coordinates all elevators and processes requests.
 */
public class ElevatorController {
    private static volatile ElevatorController instance;
    
    private final List<ElevatorCar> elevators;
    private final Map<Integer, List<Request>> pendingRequests;
    private final ElevatorScheduler scheduler;
    private final int totalFloors;
    
    private ElevatorController(int numElevators, int totalFloors, int elevatorCapacity) {
        this.elevators = new ArrayList<>();
        this.pendingRequests = new ConcurrentHashMap<>();
        this.scheduler = new NearestCarScheduler(); // Default strategy
        this.totalFloors = totalFloors;
        
        // Initialize elevators
        for (int i = 1; i <= numElevators; i++) {
            ElevatorCar elevator = new ElevatorCar(i, elevatorCapacity, 0, 0, totalFloors);
            elevators.add(elevator);
        }
    }
    
    public static ElevatorController getInstance(int numElevators, int totalFloors, int elevatorCapacity) {
        if (instance == null) {
            synchronized (ElevatorController.class) {
                if (instance == null) {
                    instance = new ElevatorController(numElevators, totalFloors, elevatorCapacity);
                }
            }
        }
        return instance;
    }
    
    public static void resetInstance() {
        instance = null;
    }
    
    /**
     * Handle external request from floor panel.
     */
    public void requestElevator(int floor, Direction direction) {
        Request request = Request.externalRequest(floor, direction);
        processRequest(request);
    }
    
    /**
     * Handle internal request from inside elevator.
     */
    public void selectFloor(int elevatorId, int destinationFloor) {
        ElevatorCar elevator = getElevatorById(elevatorId);
        if (elevator != null) {
            elevator.addRequest(destinationFloor);
            System.out.println(String.format("[Elevator %d] Internal request to floor %d", 
                elevatorId, destinationFloor));
        }
    }
    
    /**
     * Process a request using the scheduling algorithm.
     */
    private void processRequest(Request request) {
        ElevatorCar selectedElevator = scheduler.selectElevator(elevators, request);
        
        if (selectedElevator != null) {
            selectedElevator.addRequest(request.getSourceFloor());
            System.out.println(String.format("[Request] Floor %d (%s) -> Assigned to Elevator %d (currently at floor %d)", 
                request.getSourceFloor(), 
                request.getDirection(), 
                selectedElevator.getId(),
                selectedElevator.getCurrentFloor()));
        } else {
            System.out.println(String.format("[Request] Floor %d (%s) -> No available elevator", 
                request.getSourceFloor(), 
                request.getDirection()));
        }
    }
    
    /**
     * Move elevator to handle its requests.
     */
    public void moveElevator(int elevatorId) {
        ElevatorCar elevator = getElevatorById(elevatorId);
        if (elevator == null) return;
        
        Integer nextFloor = elevator.getNextFloor();
        if (nextFloor == null) {
            elevator.setStatus(ElevatorStatus.IDLE);
            elevator.setDirection(Direction.NONE);
            return;
        }
        
        // Set direction and status
        if (nextFloor > elevator.getCurrentFloor()) {
            elevator.setDirection(Direction.UP);
            elevator.setStatus(ElevatorStatus.MOVING_UP);
        } else if (nextFloor < elevator.getCurrentFloor()) {
            elevator.setDirection(Direction.DOWN);
            elevator.setStatus(ElevatorStatus.MOVING_DOWN);
        }
        
        // Simulate movement
        System.out.println(String.format("[Elevator %d] Moving from floor %d to floor %d (%s)", 
            elevatorId, 
            elevator.getCurrentFloor(), 
            nextFloor,
            elevator.getStatus()));
        
        elevator.moveToFloor(nextFloor);
        
        // Open doors
        elevator.setStatus(ElevatorStatus.DOOR_OPENING);
        System.out.println(String.format("[Elevator %d] Doors opening at floor %d", 
            elevatorId, nextFloor));
        
        // Simulate door open time
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Close doors
        elevator.setStatus(ElevatorStatus.DOOR_CLOSING);
        System.out.println(String.format("[Elevator %d] Doors closing at floor %d", 
            elevatorId, nextFloor));
    }
    
    /**
     * Get current status of all elevators.
     */
    public String getSystemStatus() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n========== ELEVATOR SYSTEM STATUS ==========\n");
        for (ElevatorCar elevator : elevators) {
            sb.append(String.format("Elevator %d: Floor %d | Status: %s | Direction: %s | Load: %d/%d | Pending: %d\n",
                elevator.getId(),
                elevator.getCurrentFloor(),
                elevator.getStatus(),
                elevator.getCurrentDirection(),
                elevator.getCurrentLoad(),
                elevator.getCapacity(),
                elevator.getTotalPendingRequests()));
        }
        sb.append("============================================\n");
        return sb.toString();
    }
    
    private ElevatorCar getElevatorById(int id) {
        return elevators.stream()
                .filter(e -> e.getId() == id)
                .findFirst()
                .orElse(null);
    }
    
    public List<ElevatorCar> getElevators() {
        return elevators;
    }
    
    public int getTotalFloors() {
        return totalFloors;
    }
}
