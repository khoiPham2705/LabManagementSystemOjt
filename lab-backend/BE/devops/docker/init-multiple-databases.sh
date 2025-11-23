#!/bin/bash
set -e

# Script to initialize MongoDB with collections
# This is optional - MongoDB Atlas is used by default

echo "MongoDB initialization script"
echo "Your project uses MongoDB Atlas (cloud): mongodb+srv://cluster0.opnxhdw.mongodb.net"
echo "Database: Laboratory-Management"
echo ""
echo "If using local MongoDB, collections will be created automatically by Spring Boot"
echo "No initialization needed for MongoDB - collections are created on first insert"
