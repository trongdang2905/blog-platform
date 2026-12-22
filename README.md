# Blog Platform

Community blogging platform with topics, comments, likes and a moderation workflow. Built as a team project with Spring Boot.

[![CI](https://github.com/trongdang2905/blog-platform/actions/workflows/ci.yml/badge.svg)](https://github.com/trongdang2905/blog-platform/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1-brightgreen)
![SQL Server](https://img.shields.io/badge/SQL%20Server-2022-red)

## Features

**Members**
- Register and sign in
- Create and edit posts with images (ImageKit)
- Comment, like and save posts
- Search posts and browse by topic
- Report inappropriate posts

**Moderators**
- Moderation dashboard
- Review reported posts and resolve reports
- Hide or pin posts

**Administrators**
- Manage topics
- Manage users: change roles, activate or deactivate accounts
- Pagination, search and filtering on management pages

## Tech stack

| Layer | Technology |
|---|---|
| Backend | Java 21, Spring Boot 4, Spring MVC, Spring Data JPA, Bean Validation |
| Database | Microsoft SQL Server |
| Storage | ImageKit |
| Frontend | Thymeleaf |
| Testing | JUnit 5, Mockito, H2 |

## Architecture

```
com.group2.blogplatform
├── config/            ImageKit configuration
├── controller/        MVC controllers for members, moderators and admins
├── service/           Service interfaces
│   └── implementation/ Service implementations
├── repository/        Spring Data JPA repositories
├── entity/            JPA entities: Post, Comment, Topic, Report, User...
├── request/           Request DTOs with validation
├── response/          Response DTOs
└── exception/         Custom exceptions and global handling
```

## Getting started

**Requirements:** JDK 21+, SQL Server.

1. Create the database:
   ```sql
   CREATE DATABASE BlogPlatform_DB;
   ```
2. Set the environment variables:

   | Variable | Required | Description |
   |---|---|---|
   | `DB_PASSWORD` | yes | SQL Server password |
   | `DB_USERNAME` | no | SQL Server user, default `sa` |
   | `DB_URL` | no | JDBC URL, default `localhost:1433/BlogPlatform_DB` |
   | `IMAGEKIT_PRIVATE_KEY` | for image upload | ImageKit private key |

3. Run:
   ```bash
   ./mvnw spring-boot:run
   ```
   Open http://localhost:8080. Tables are created automatically on first start.

## Testing

```bash
./mvnw test
```

Tests use an in-memory H2 database, so no SQL Server is needed. They cover:

- `LikeServiceImplTest`: liking, unliking, duplicate and concurrent likes, hidden posts
- `ReportServiceImplTest`: report validation and one report per user per post or comment
- `ModerationServiceImplTest`: resolving a report hides the post, rejecting keeps it, pinning

CI runs the same tests on every push and pull request.

## Team

Built by a team of students. See the [contributors](https://github.com/trongdang2905/blog-platform/graphs/contributors) page.
