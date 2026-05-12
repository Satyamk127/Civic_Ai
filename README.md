# CivicAi (Spring Boot)

Citizen complaints ko submit/track/manage karne ke liye web app, jisme AI-based complaint classification + priority, Google OAuth2 login, email notifications, aur role-based dashboards (Citizen/Officer/Admin) available hain.

## Features

##
- **Citizen**
  - Registration/Login (Google OAuth2 support)
  - Complaint submit (location + optional photos)
  - AI analysis: category/priority suggestion
  - My complaints + status tracking (Pending/Progress/Solved)
  - Profile & password update, forgot/reset password (email link)
- **Officer**
  - Assigned complaints view + update (remark/expected date + photos)
  - Status changes (Progress/Solved)
- **Admin**
  - All complaints overview + filters (status/priority)
  - Officers management (enable/disable) + citizens list

## Tech Stack
- Java **17**
- Spring Boot **3.x**
- Spring MVC + Thymeleaf
- Spring Security + OAuth2 Client
- Spring Data JPA + MySQL
- Spring Mail (Gmail SMTP)
- Spring AI (`spring-ai-starter-model-openai`) with **Groq OpenAI-compatible** endpoint
- JWT libs (project me included)

## Project Location
- Maven module: `Civic_Ai/CivicAi`
- Config: `src/main/resources/application.properties`

## Prerequisites
- **JDK 17**
- **MySQL** (local)
- (Optional) **Google OAuth2** credentials
- (Optional) **Gmail App Password** (SMTP)
- (Optional) **Groq API key** (AI classification)

## Run (Local)
PowerShell (repo root se):
```powershell
cd Civic_Ai\CivicAi
.\mvnw spring-boot:run
```

App default port:
- `http://localhost:9090`

## Database Setup (MySQL)
By default app yeh DB use karta hai:
- `jdbc:mysql://localhost:3306/civicai?createDatabaseIfNotExist=true...`

Ensure MySQL running ho aur `application.properties` me username/password correct ho.

## Configuration (Important: Secrets)
`src/main/resources/application.properties` me **real secrets** (DB password, Google client secret, Gmail app password, Groq API key) currently hardcoded hain.

Recommended:
1. Secrets ko **commit mat karo** (public repo me bilkul nahi).
2. Local ke liye `application.properties` me values set rakho, aur team/public sharing ke liye separate `application-local.properties` / environment variables use karo.

Key properties (aapke project me used):
- `server.port=9090`
- `spring.datasource.*` (MySQL)
- `spring.security.oauth2.client.registration.google.*`
  - Redirect URI (note): `http://localhost:9090/login/oauth2/code/google`
- `spring.mail.*` (Gmail SMTP)
- `spring.ai.openai.api-key`
- `spring.ai.openai.base-url=https://api.groq.com/openai`
- `spring.ai.openai.chat.options.model=openai/gpt-oss-120b`
- `admin.name`, `admin.email`, `admin.password`

## Admin Login
- Admin user app startup par `DataInitializer` create karta hai (agar DB me exist na ho).
- Admin credentials `application.properties` ke `admin.email` / `admin.password` se aate hain.

## Pages / Routes (High-level)
- Public:
  - `/` (home)
  - `/civic_login`
  - `/citizen_register`
- Citizen:
  - `/citizen/home`
  - `/citizen/complaint-submit`
  - `/citizen/my-complaint`
- Officer:
  - `/officer/home`
  - `/officer/my-complaint`
- Admin:
  - `/admin/home`
  - `/admin/complaints`
  - `/admin/officers`
  - `/admin/citizens`

## Build
```powershell uesd
cd Civic_Ai\CivicAi
.\mvnw clean package
```

## Notes
- File upload limit:
  - `spring.servlet.multipart.max-file-size=100MB`
  - `spring.servlet.multipart.max-request-size=100MB`
- If Google OAuth2 configured nahi hai, normal login/registration flows use karein (project ke current setup ke hisaab se).
