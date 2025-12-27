package com.elevator.model;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Request {
    private final int sourceFloor;
    private final int destinationFloor;
    private final Direction direction;
    private final LocalDateTime timestamp;
    private final RequestType type;
    
    public Request(int sourceFloor, int destinationFloor, RequestType type) {
        this.sourceFloor = sourceFloor;
        this.destinationFloor = destinationFloor;
        this.type = type;
        this.timestamp = LocalDateTime.now();
        
        // Determine direction
        if (destinationFloor > sourceFloor) {
            this.direction = Direction.UP;
        } else if (destinationFloor < sourceFloor) {
            this.direction = Direction.DOWN;
        } else {
            this.direction = Direction.NONE;
        }
    }
    
    public static Request externalRequest(int floor, Direction direction) {
        // External request from floor panel
        int destination = (direction == Direction.UP) ? floor + 1 : floor - 1;
        return new Request(floor, destination, RequestType.EXTERNAL);
    }
    
    public static Request internalRequest(int currentFloor, int destinationFloor) {
        // Internal request from inside elevator
        return new Request(currentFloor, destinationFloor, RequestType.INTERNAL);
    }
}
