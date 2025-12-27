package com.elevator;

import com.elevator.model.Direction;
import com.elevator.model.ElevatorCar;
import com.elevator.model.ElevatorStatus;
import com.elevator.service.ElevatorController;
import org.junit.jupiter.api.*;
import static org.assertj.core.api.Assertions.*;

class ElevatorSystemTest {
    private ElevatorController controller;
    
    @BeforeEach
    void setUp() {
        ElevatorController.resetInstance();
        controller = ElevatorController.getInstance(3, 10, 8);
    }
    
    @Test
    @DisplayName("Should initialize elevator system correctly")
    void shouldInitializeSystem() {
        assertThat(controller.getElevators()).hasSize(3);
        assertThat(controller.getTotalFloors()).isEqualTo(10);
        
        for (ElevatorCar elevator : controller.getElevators()) {
            assertThat(elevator.getCurrentFloor()).isEqualTo(0);
            assertThat(elevator.getStatus()).isEqualTo(ElevatorStatus.IDLE);
            assertThat(elevator.getCapacity()).isEqualTo(8);
        }
    }
    
    @Test
    @DisplayName("Should handle external request")
    void shouldHandleExternalRequest() {
        controller.requestElevator(5, Direction.UP);
        
        // At least one elevator should have the request
        boolean hasRequest = controller.getElevators().stream()
                .anyMatch(e -> e.hasRequests());
        
        assertThat(hasRequest).isTrue();
    }
    
    @Test
    @DisplayName("Should handle internal floor selection")
    void shouldHandleInternalSelection() {
        controller.selectFloor(1, 7);
        
        ElevatorCar elevator = controller.getElevators().get(0);
        assertThat(elevator.hasRequests()).isTrue();
    }
    
    @Test
    @DisplayName("Should move elevator to requested floor")
    void shouldMoveElevatorToFloor() {
        controller.selectFloor(1, 5);
        controller.moveElevator(1);
        
        ElevatorCar elevator = controller.getElevators().get(0);
        assertThat(elevator.getCurrentFloor()).isEqualTo(5);
    }
    
    @Test
    @DisplayName("Should handle multiple concurrent requests")
    void shouldHandleMultipleRequests() {
        controller.requestElevator(2, Direction.UP);
        controller.requestElevator(5, Direction.DOWN);
        controller.requestElevator(8, Direction.UP);
        
        int totalRequests = controller.getElevators().stream()
                .mapToInt(ElevatorCar::getTotalPendingRequests)
                .sum();
        
        assertThat(totalRequests).isGreaterThan(0);
    }
}
