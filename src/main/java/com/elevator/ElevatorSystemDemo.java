package com.elevator;

import com.elevator.model.Direction;
import com.elevator.service.ElevatorController;

/**
 * Demo application showing elevator system usage.
 */
public class ElevatorSystemDemo {
    
    public static void main(String[] args) throws InterruptedException {
        System.out.println("===========================================");
        System.out.println("   ELEVATOR SYSTEM DEMONSTRATION");
        System.out.println("===========================================\n");
        
        // Initialize system: 3 elevators, 10 floors, capacity 8 people
        ElevatorController controller = ElevatorController.getInstance(3, 10, 8);
        
        System.out.println("System initialized with 3 elevators, 10 floors\n");
        
        // Demo 1: Basic requests
        demo1BasicRequests(controller);
        
        // Demo 2: Multiple concurrent requests
        demo2ConcurrentRequests(controller);
        
        // Demo 3: Internal requests
        demo3InternalRequests(controller);
        
        System.out.println("\n===========================================");
        System.out.println("   DEMONSTRATION COMPLETE");
        System.out.println("===========================================");
    }
    
    private static void demo1BasicRequests(ElevatorController controller) throws InterruptedException {
        System.out.println("[DEMO 1] Basic Elevator Requests");
        System.out.println("-----------------------------------\n");
        
        // Person on floor 0 wants to go up
        System.out.println("Person on floor 0 presses UP button");
        controller.requestElevator(0, Direction.UP);
        Thread.sleep(200);
        
        // Move elevator to handle request
        controller.moveElevator(1);
        Thread.sleep(200);
        
        // Person on floor 5 wants to go down
        System.out.println("\nPerson on floor 5 presses DOWN button");
        controller.requestElevator(5, Direction.DOWN);
        Thread.sleep(200);
        
        controller.moveElevator(2);
        
        System.out.println(controller.getSystemStatus());
    }
    
    private static void demo2ConcurrentRequests(ElevatorController controller) throws InterruptedException {
        System.out.println("\n[DEMO 2] Multiple Concurrent Requests");
        System.out.println("-----------------------------------\n");
        
        // Multiple people requesting elevators
        System.out.println("Multiple floors requesting elevators...");
        controller.requestElevator(2, Direction.UP);
        controller.requestElevator(7, Direction.DOWN);
        controller.requestElevator(4, Direction.UP);
        controller.requestElevator(9, Direction.DOWN);
        
        Thread.sleep(300);
        
        // Process requests
        System.out.println("\nProcessing requests...");
        for (int i = 1; i <= 3; i++) {
            controller.moveElevator(i);
            Thread.sleep(200);
        }
        
        System.out.println(controller.getSystemStatus());
    }
    
    private static void demo3InternalRequests(ElevatorController controller) throws InterruptedException {
        System.out.println("\n[DEMO 3] Internal Floor Selection");
        System.out.println("-----------------------------------\n");
        
        // Person inside elevator 1 selects floor 8
        System.out.println("Person inside Elevator 1 selects floor 8");
        controller.selectFloor(1, 8);
        Thread.sleep(200);
        
        controller.moveElevator(1);
        Thread.sleep(200);
        
        // Person inside elevator 2 selects floor 3
        System.out.println("\nPerson inside Elevator 2 selects floor 3");
        controller.selectFloor(2, 3);
        Thread.sleep(200);
        
        controller.moveElevator(2);
        
        System.out.println(controller.getSystemStatus());
    }
}
