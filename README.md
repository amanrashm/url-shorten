URL Shortener Service 
A Spring Boot application for shortening URLs with reactive support, domain analytics, and comprehensive testing. 

Features 
URL Shortening: Convert long URLs to short codes using Base62 encoding 
URL Redirection: Automatic 302 redirect to original URLs 
Domain Metrics: Track top domains by usage count 
Dual API: Both synchronous and reactive endpoints 
Web Preview: HTML interface to view all stored URLs 
Thread-Safe: Concurrent operations using ConcurrentHashMap and AtomicLong 
Virtual Threads: Java 21+ virtual threads for improved performance 

Technology Stack 
Java 21+ 
Spring Boot 3.x 
Spring WebFlux (Reactive) 
JUnit 5 & Mockito (Testing) 
Maven 

Quick Start 

Prerequisites 
Java 21 or higher 
Maven 3.8+ 
Run the Application 
# Clone and navigate to project 
git clone < https://github.com/amanrashm/url-shorten> 
cd url-shortener 
 
# Build and run 
./mvnw spring-boot:run 

Application starts at: http://localhost:8080 

API Endpoints 

1. Shorten URL 
POST /api/v1/shorten 
Content-Type: application/json 
{ 
  "originalUrl": "https://www.example.com/long/url" 
} 
# Response 
{ 
  "shortUrl": "http://localhost:8080/u/1" 
} 

2. Redirect to Original URL 
GET /u/{shortCode} 
# Example: GET /u/1 
# Redirects to: https://www.example.com/long/url 

3. Get Top Domains 
GET /api/v1/metrics/top-domains 
# Response 
{ 
  "example.com": 15, 
  "google.com": 8, 
  "github.com": 5 
} 

4. Preview All URLs 
GET /preview/{shortCode} 
# Returns HTML page with table of all URLs

5. Reactive Shorten URL 
POST /reactive/api/v1/shorten 
Content-Type: application/json
{ 
  "originalUrl": "https://www.example.com/another/url" 

Test Coverage 
60+ test cases 
95%+ code coverage 
Unit, integration, and reactive tests included 

Configuration 
File: src/main/resources/application.yml 

spring: 
  threads: 
    virtual: 
      enabled: true  # Enable Java 21 Virtual Threads 
Constants: ApplicationConstants.java - BASE_SHORT_URL: Short URL prefix - TOP_DOMAIN_LIMIT: Number of top domains to return (default: 3) 

Usage Examples 
Example 1: Shorten a URL 
curl -X POST http://localhost:8080/api/v1/shorten \ 
  -H "Content-Type: application/json" \ 
  -d '{"originalUrl": "https://www.github.com/user/repo"}' 

Example 2: Access Shortened URL 
# Browser or curl 
curl -L http://localhost:8080/u/1 

Example 3: View Metrics 
curl http://localhost:8080/api/v1/metrics/top-domains 

Design Highlights 
Base62 Encoding 
Generates short, URL-safe codes (0-9, A-Z, a-z) 
Example: ID 1000 → “G8” 
Concurrency 
AtomicLong: Thread-safe sequence generation 
ConcurrentHashMap: Lock-free data storage 
Virtual Threads: Scalable request handling 
Deduplication 
Returns existing short code for duplicate URLs 
Prevents unnecessary storage 
Build 
# Clean and build 
./mvnw clean install 
# Package JAR 
./mvnw package 
# Run JAR 
java -jar target/url-shortener-0.0.1-SNAPSHOT.jar 

Author 
Aman Raj
Email: amanrashm@gmail.com 
GitHub: @ amanrashm 
 

Built with Spring Boot 
