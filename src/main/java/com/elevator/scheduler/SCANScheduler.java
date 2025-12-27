package com.elevator.scheduler;

import com.elevator.model.Direction;
import com.elevator.model.ElevatorCar;
import com.elevator.model.ElevatorStatus;
import com.elevator.model.Request;

import java.util.List;

/**
 * SCAN Scheduler - Elevator continues in one direction until no more requests.
 * Similar to SCAN disk scheduling algorithm.
 * Goes to the top/bottom even if no requests there.
 */
public class SCANScheduler implements ElevatorScheduler {
    
    @Override
    public ElevatorCar selectElevator(List<ElevatorCar> elevators, Request request) {
        ElevatorCar bestElevator = null;
        int bestScore = Integer.MAX_VALUE;
        
        for (ElevatorCar elevator : elevators) {
            // Skip elevators in maintenance or emergency
            if (elevator.getStatus() == ElevatorStatus.MAINTENANCE || 
                elevator.getStatus() == ElevatorStatus.EMERGENCY) {
                continue;
            }
            
            // Skip full elevators
            if (elevator.isFull()) {
                continue;
            }
            
            int score = calculateScore(elevator, request);
            
            if (score < bestScore) {
                bestScore = score;
                bestElevator = elevator;
            }
        }
        
        return bestElevator;
    }
    
    private int calculateScore(ElevatorCar elevator, Request request) {
        int elevatorFloor = elevator.getCurrentFloor();
        int requestFloor = request.getSourceFloor();
        Direction elevatorDirection = elevator.getCurrentDirection();
        Direction requestDirection = request.getDirection();
        
        // If elevator is idle, simple distance
        if (elevator.getStatus() == ElevatorStatus.IDLE) {
            return Math.abs(elevatorFloor - requestFloor);
        }
        
        // SCAN algorithm: if moving in same direction and request is ahead
        if (elevatorDirection == requestDirection) {
            if (elevatorDirection == Direction.UP && requestFloor >= elevatorFloor) {
                // Elevator going up, request is above - can pick up on the way
                return requestFloor - elevatorFloor;
            } else if (elevatorDirection == Direction.DOWN && requestFloor <= elevatorFloor) {
                // Elevator going down, request is below - can pick up on the way
                return elevatorFloor - requestFloor;
            }
        }
        
        // Otherwise, elevator needs to complete current direction first
        // Calculate distance to complete current sweep + distance to request
        int distanceToEnd;
        if (elevatorDirection == Direction.UP) {
            distanceToEnd = elevator.getMaxFloor() - elevatorFloor;
        } else {
            distanceToEnd = elevatorFloor - elevator.getMinFloor();
        }
        
        int distanceFromEnd = Math.abs(requestFloor - 
            (elevatorDirection == Direction.UP ? elevator.getMaxFloor() : elevator.getMinFloor()));
        
        return distanceToEnd + distanceFromEnd + 100; // Penalty for waiting
    }
}
