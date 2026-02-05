#!/bin/bash

# Personal Finance Manager Build Script
# Creates Pre-Beta.jar with all compiled classes

echo "Building Personal Finance Manager - Beta Release..."

# Change to project root
cd "$(dirname "$0")"

# Clean previous build
echo "Cleaning previous build..."
rm -rf build/
mkdir -p build/classes

# Compile all Java source files
echo "Compiling source files..."
javac -d build/classes -cp src src/*.java

if [ $? -eq 0 ]; then
    echo "Compilation successful!"
    
    # Create JAR file
    echo "Creating Beta.jar..."
    cd build/classes
    jar cfe ../../Beta.jar PersonalFinanceManager *.class
    cd ../..
    
    echo "Build completed successfully!"
    echo "Beta.jar created in project root."
    
    # Show JAR contents
    echo ""
    echo "JAR contents:"
    jar tf Beta.jar | sort
    
else
    echo "Compilation failed!"
    exit 1
fi
