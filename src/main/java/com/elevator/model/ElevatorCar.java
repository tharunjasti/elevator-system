package com.elevator.model;

import lombok.Getter;
import lombok.Setter;

import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.locks.ReentrantLock;

@Getter
public class ElevatorCar {
    private final int id;
    private final int capacity;
    private int currentFloor;
    private Direction currentDirection;
    private ElevatorStatus status;
    private int currentLoad;
    
    private final Queue<Integer> upQueue;
    private final Queue<Integer> downQueue;
    private final ReentrantLock lock;
    
    @Setter
    private int minFloor;
    @Setter
    private int maxFloor;
    
    public ElevatorCar(int id, int capacity, int initialFloor, int minFloor, int maxFloor) {
        this.id = id;
        this.capacity = capacity;
        this.currentFloor = initialFloor;
        this.currentDirection = Direction.NONE;
        this.status = ElevatorStatus.IDLE;
        this.currentLoad = 0;
        this.minFloor = minFloor;
        this.maxFloor = maxFloor;
        
        this.upQueue = new ConcurrentLinkedQueue<>();
        this.downQueue = new ConcurrentLinkedQueue<>();
        this.lock = new ReentrantLock();
    }
    
    public void addRequest(int floor) {
        lock.lock();
        try {
            if (floor > currentFloor) {
                upQueue.offer(floor);
            } else if (floor < currentFloor) {
                downQueue.offer(floor);
            }
        } finally {
            lock.unlock();
        }
    }
    
    public void moveToFloor(int floor) {
        this.currentFloor = floor;
    }
    
    public void setStatus(ElevatorStatus status) {
        this.status = status;
    }
    
    public void setDirection(Direction direction) {
        this.currentDirection = direction;
    }
    
    public boolean isFull() {
        return currentLoad >= capacity;
    }
    
    public void addPassenger() {
        if (currentLoad < capacity) {
            currentLoad++;
        }
    }
    
    public void removePassenger() {
        if (currentLoad > 0) {
            currentLoad--;
        }
    }
    
    public boolean hasRequestsInDirection(Direction direction) {
        if (direction == Direction.UP) {
            return !upQueue.isEmpty();
        } else if (direction == Direction.DOWN) {
            return !downQueue.isEmpty();
        }
        return false;
    }
    
    public Integer getNextFloor() {
        lock.lock();
        try {
            if (currentDirection == Direction.UP && !upQueue.isEmpty()) {
                return upQueue.poll();
            } else if (currentDirection == Direction.DOWN && !downQueue.isEmpty()) {
                return downQueue.poll();
            } else if (!upQueue.isEmpty()) {
                currentDirection = Direction.UP;
                return upQueue.poll();
            } else if (!downQueue.isEmpty()) {
                currentDirection = Direction.DOWN;
                return downQueue.poll();
            }
            return null;
        } finally {
            lock.unlock();
        }
    }
    
    public boolean hasRequests() {
        return !upQueue.isEmpty() || !downQueue.isEmpty();
    }
    
    public int getTotalPendingRequests() {
        return upQueue.size() + downQueue.size();
    }
}
