# Use official OpenJDK image
FROM openjdk:20-jdk

# Set working directory in container
WORKDIR /app

# Copy Java files to container
COPY . /app

# Compile Java files
RUN javac Hello.java

# Command to run the Java program
CMD ["java", "Hello"]
