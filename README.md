# GitHub Proxy API

## Description

This application is a REST API that acts as a proxy to the GitHub API (https://developer.github.com/v3).

It allows fetching GitHub repositories for a given user, filtering out forked repositories, and enriching the response with branch information.

## Features

- List all non-forked repositories for a given GitHub user
- For each repository:
  - repository name
  - owner login
  - list of branches with:
    - branch name
    - last commit SHA
- Handles non-existing GitHub users with proper 404 response

## API

### Get repositories for user

GET /repositories/{username}

### Success response (200)

[
  {
    "repositoryName": "repo1",
    "ownerLogin": "username",
    "branches": [
      {
        "branchName": "master",
        "commitSha": "abc123"
      }
    ]
  }
]

### Error response (404)

{
  "status": 404,
  "message": "User not found"
}

## Configuration

Default GitHub API URL:

github.api.url=https://api.github.com

You can override it in application.properties.

## Testing

Only integration tests are included.

Tests use:
- Spring Boot Test
- MockMvc
- WireMock (to simulate GitHub API)

Run tests:

./gradlew test

## Architecture

- Controller – REST layer
- Service – business logic
- Client – GitHub API communication
- DTO – data transfer objects
- Exception handler – error handling

No WebFlux, no security, no persistence layer.

## Tech Stack

- Java 25
- Spring Boot 4
- Spring Web
- Gradle (Kotlin DSL)
- WireMock
- JUnit 5

## Notes

- No pagination support
- Application acts as a lightweight proxy to GitHub API
