package com.elevator.scheduler;

import com.elevator.model.Direction;
import com.elevator.model.ElevatorCar;
import com.elevator.model.ElevatorStatus;
import com.elevator.model.Request;

import java.util.List;

/**
 * LOOK Scheduler - Optimized SCAN algorithm.
 * Reverses direction when no more requests ahead, instead of going to the end.
 * More efficient than SCAN for typical elevator usage patterns.
 */
public class LOOKScheduler implements ElevatorScheduler {
    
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
        
        // LOOK algorithm: if moving in same direction and request is ahead
        if (elevatorDirection == requestDirection) {
            if (elevatorDirection == Direction.UP && requestFloor >= elevatorFloor) {
                // Elevator going up, request is above - can pick up on the way
                return requestFloor - elevatorFloor;
            } else if (elevatorDirection == Direction.DOWN && requestFloor <= elevatorFloor) {
                // Elevator going down, request is below - can pick up on the way
                return elevatorFloor - requestFloor;
            }
        }
        
        // LOOK optimization: reverse when no more requests ahead
        // instead of going all the way to the end
        int requestsAhead = countRequestsInDirection(elevator, elevatorDirection);
        
        if (requestsAhead == 0) {
            // Can reverse direction immediately
            return Math.abs(elevatorFloor - requestFloor) + 10; // Small penalty
        }
        
        // Otherwise, need to complete pending requests first
        int distanceToComplete = estimateDistanceToComplete(elevator, elevatorDirection);
        int distanceBack = Math.abs(requestFloor - elevatorFloor);
        
        return distanceToComplete + distanceBack + 50; // Penalty for waiting
    }
    
    private int countRequestsInDirection(ElevatorCar elevator, Direction direction) {
        if (direction == Direction.UP) {
            return elevator.getUpQueue().size();
        } else if (direction == Direction.DOWN) {
            return elevator.getDownQueue().size();
        }
        return 0;
    }
    
    private int estimateDistanceToComplete(ElevatorCar elevator, Direction direction) {
        // Estimate distance to complete current direction
        // In real implementation, would look at actual request floors
        int pending = countRequestsInDirection(elevator, direction);
        return pending * 2; // Rough estimate: 2 floors per request
    }
}
