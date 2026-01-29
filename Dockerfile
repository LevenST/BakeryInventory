# Use Eclipse Temurin 17 as base image for Java 17 support
FROM eclipse-temurin:17-jdk

# Install Maven for dependency management
RUN apt-get update && \
    apt-get install -y maven && \
    apt-get clean && \
    rm -rf /var/lib/apt/lists/*

# Set working directory
WORKDIR /app

# Copy project files
COPY pom.xml .
COPY src ./src
COPY sample_*.csv ./

# Create any required database directory
RUN mkdir -p /app/data

# Download dependencies (this creates a cache layer)
RUN mvn dependency:go-offline

# Default to bash shell for development
CMD ["/bin/bash"]