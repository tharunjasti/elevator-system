#!/bin/bash

# Create exception classes
cat > src/main/java/com/elevator/exception/ElevatorException.java << 'EOF'
package com.elevator.exception;

public class ElevatorException extends RuntimeException {
    public ElevatorException(String message) {
        super(message);
    }
    
    public ElevatorException(String message, Throwable cause) {
        super(message, cause);
    }
}
EOF

cat > src/main/java/com/elevator/exception/ElevatorFullException.java << 'EOF'
package com.elevator.exception;

public class ElevatorFullException extends ElevatorException {
    public ElevatorFullException(String message) {
        super(message);
    }
}
EOF

cat > src/main/java/com/elevator/exception/InvalidFloorException.java << 'EOF'
package com.elevator.exception;

public class InvalidFloorException extends ElevatorException {
    public InvalidFloorException(String message) {
        super(message);
    }
}
EOF

# Create .gitignore
cat > .gitignore << 'EOF'
target/
*.iml
.idea/
.vscode/
.DS_Store
*.log
EOF

# Create logback.xml
cat > src/main/resources/logback.xml << 'EOF'
<configuration>
    <appender name="STDOUT" class="ch.qos.logback.core.ConsoleAppender">
        <encoder>
            <pattern>%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n</pattern>
        </encoder>
    </appender>

    <root level="INFO">
        <appender-ref ref="STDOUT" />
    </root>
    
    <logger name="com.elevator" level="DEBUG" />
</configuration>
EOF

echo "Created exception classes and config files"
