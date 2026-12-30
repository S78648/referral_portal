# referral-portal

Overview

Referral Portal is a web-based application designed to manage employee referrals within an organization. The system allows employees to refer candidates, track referral status, and manage rewards or incentives.

Built with Spring Boot for the backend, the application uses Spring Security for authentication and authorization, JPA/Hibernate for persistence, and exposes RESTful APIs for frontend consumption.

Table of Contents

1.Features

2.Technology Stack

3.Project Structure

4.Getting Started

5.Configuration

6.API Endpoints

7.Contributing

8.License

Features

Employee referral submission

Referral status tracking

Basic authentication and security

RESTful APIs for all functionalities

Technology Stack

Backend: Java, Spring Boot, Spring Security, Spring Data JPA

Database: MS Sql (for development)

Build Tool: Gradle

Other: Lombok, Swagger

referral-portal/
├── src/main/java/com/portal/referralportal/
│   ├── config/               # Spring Security & App Configurations
│   ├── controller/           # REST Controllers
│   ├── service/              # Business logic
│   ├── repository/           # JPA Repositories
│   ├── model/                # Entity & DTO classes
│   ├── aspect/               # AOP for logging/tracing
│   └── ReferralPortalApplication.java  # Main Spring Boot class
├── src/main/resources/
│   ├── application.properties # Application configuration
│   └── data.sql               # Optional initial data
├── pom.xml                     # Maven build file
└── README.md

Getting Started

Prerequisites



