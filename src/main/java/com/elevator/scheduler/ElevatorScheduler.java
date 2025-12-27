package com.elevator.scheduler;

import com.elevator.model.ElevatorCar;
import com.elevator.model.Request;

import java.util.List;

/**
 * Strategy interface for elevator scheduling algorithms.
 * Different implementations provide different elevator selection strategies.
 */
public interface ElevatorScheduler {
    /**
     * Select the best elevator to handle a request.
     * 
     * @param elevators List of available elevators
     * @param request The request to be served
     * @return The selected elevator, or null if no elevator is available
     */
    ElevatorCar selectElevator(List<ElevatorCar> elevators, Request request);
}
