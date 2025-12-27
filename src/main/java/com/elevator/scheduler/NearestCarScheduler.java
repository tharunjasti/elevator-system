package com.elevator.scheduler;

import com.elevator.model.Direction;
import com.elevator.model.ElevatorCar;
import com.elevator.model.ElevatorStatus;
import com.elevator.model.Request;

import java.util.List;

/**
 * Nearest Car Scheduler - Selects the closest available elevator.
 * Prioritizes idle elevators, then elevators moving in the same direction.
 */
public class NearestCarScheduler implements ElevatorScheduler {
    
    @Override
    public ElevatorCar selectElevator(List<ElevatorCar> elevators, Request request) {
        ElevatorCar bestElevator = null;
        int minDistance = Integer.MAX_VALUE;
        
        for (ElevatorCar elevator : elevators) {
            // Skip elevators in maintenance or emergency mode
            if (elevator.getStatus() == ElevatorStatus.MAINTENANCE || 
                elevator.getStatus() == ElevatorStatus.EMERGENCY) {
                continue;
            }
            
            // Skip full elevators
            if (elevator.isFull()) {
                continue;
            }
            
            int distance = Math.abs(elevator.getCurrentFloor() - request.getSourceFloor());
            
            // Prioritize idle elevators
            if (elevator.getStatus() == ElevatorStatus.IDLE) {
                if (distance < minDistance) {
                    minDistance = distance;
                    bestElevator = elevator;
                }
            }
            // If elevator is moving in the same direction and can pick up
            else if (isElevatorSuitable(elevator, request)) {
                if (distance < minDistance) {
                    minDistance = distance;
                    bestElevator = elevator;
                }
            }
        }
        
        return bestElevator;
    }
    
    private boolean isElevatorSuitable(ElevatorCar elevator, Request request) {
        Direction elevatorDirection = elevator.getCurrentDirection();
        int elevatorFloor = elevator.getCurrentFloor();
        int requestFloor = request.getSourceFloor();
        Direction requestDirection = request.getDirection();
        
        // Elevator moving up and request is above and wants to go up
        if (elevatorDirection == Direction.UP && requestFloor > elevatorFloor && requestDirection == Direction.UP) {
            return true;
        }
        
        // Elevator moving down and request is below and wants to go down
        if (elevatorDirection == Direction.DOWN && requestFloor < elevatorFloor && requestDirection == Direction.DOWN) {
            return true;
        }
        
        return false;
    }
}
