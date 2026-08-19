# AI-Powered Online Examination System

A full-stack desktop examination platform built with **Java, JDBC, MySQL, and OOP** (Swing UI). It provides separate **Admin** and **Student** portals, secure authentication, a configurable per-exam negative-marking engine, and a rule-based AI insight engine that turns raw scores into personalized feedback.

> Built to match the project summary: *"Developed a full-stack examination platform with separate Admin and Student portals, secure hashed-password authentication, and JDBC-driven CRUD operations across Users, Exams, Questions, and Results tables in MySQL."*

---

## Features

| Area | What it does |
|---|---|
| **Authentication** | Salted + stretched SHA-256 password hashing (100,000 iterations), unique per-user salt, constant-time comparison. No plaintext passwords ever touch the database. |
| **Admin — Exam Management** | Create/edit exams with configurable subject, duration, and a positive/negative marks scheme (e.g. `+2 / -0.5`). Toggle exams active/inactive. |
| **Admin — Question Bank** | Full CRUD on MCQ questions mapped to each exam (4 options + correct answer). |
| **Admin — Results & Insights** | Per-exam leaderboard plus class-wide AI-generated insights (average score, auto-submit rate, integrity signals). |
| **Student — Exam Delivery** | Per-student **randomized question order** and **randomized option order** (so no two students see the same layout), a live countdown timer, and **auto-submission** the instant time runs out. |
| **Student — Integrity monitoring** | Detects window/tab-switching (`WindowFocusListener`) during an active attempt, counts it, warns the student live, and stores it with the result for admin review. |
| **Scoring Engine** | A single, reusable `ScoringEngine` class reads each exam's own `+marks/-marks` configuration — nothing is hard-coded, so every exam can have a different scoring scheme without touching code. |
| **AI Performance Insights** | A transparent, rule-based recommendation engine (`InsightEngine`) analyzes accuracy, guess rate, pacing, and focus-loss signals to generate instant, personalized feedback for students and aggregated insights for admins. No external API calls — fully self-contained and auditable. |

---

## Tech Stack

- **Language:** Java 17
- **UI:** Java Swing
- **Persistence:** JDBC + MySQL 8
- **Build:** Maven
- **Design:** Layered OOP architecture — `model` → `dao` → `engine` → `ui`

---

## Project Structure

```
ai-powered-exam-system/
├── pom.xml
├── database/
│   ├── schema.sql            # tables + seed admin account
│   └── sample_data.sql       # optional demo exam + questions
├── src/main/
│   ├── java/com/examsystem/
│   │   ├── Main.java                     # app entry point
│   │   ├── model/                        # User, Exam, Question, Result
│   │   ├── db/DBConnection.java          # JDBC connection factory
│   │   ├── dao/                          # UserDAO, ExamDAO, QuestionDAO, ResultDAO
│   │   ├── engine/
│   │   │   ├── ScoringEngine.java        # configurable negative-marking engine
│   │   │   └── InsightEngine.java        # rule-based AI feedback generator
│   │   ├── util/                         # PasswordUtil, Session
│   │   └── ui/
│   │       ├── LoginFrame.java / RegisterFrame.java
│   │       ├── admin/                    # AdminDashboard + 3 management panels
│   │       └── student/                  # StudentDashboard, ExamFrame, ResultFrame
│   └── resources/
│       └── db.properties.example         # copy to db.properties with your creds
└── README.md
```

---

## Database Schema

Four tables, exactly as described in the project scope: **Users, Exams, Questions, Results**.

```
users        (user_id PK, username, password_hash, salt, full_name, email, role)
exams        (exam_id PK, title, subject, duration_minutes,
              positive_marks, negative_marks, is_active, created_by FK->users)
questions    (question_id PK, exam_id FK->exams, question_text,
              option_a..d, correct_option)
results      (result_id PK, exam_id FK->exams, student_id FK->users,
              total_questions, correct_answers, wrong_answers, unattempted,
              score, max_score, tab_switch_count, auto_submitted,
              time_taken_seconds, submitted_at)
```

Full DDL with constraints and indexes is in [`database/schema.sql`](database/schema.sql).

---

## Getting Started

### Prerequisites
- **JDK 17+**
- **Maven 3.6+**
- **MySQL 8.0+** running locally (or reachable over network)

### 1. Clone and set up the database

```bash
git clone https://github.com/<your-username>/ai-powered-exam-system.git
cd ai-powered-exam-system

mysql -u root -p < database/schema.sql
mysql -u root -p < database/sample_data.sql   # optional: adds a demo exam
```

`schema.sql` seeds a ready-to-use admin account:

```
username: admin
password: Admin@123
```

### 2. Configure your database credentials

```bash
cp src/main/resources/db.properties.example src/main/resources/db.properties
```

Edit `db.properties` with your local MySQL username/password. This file is git-ignored, so your credentials never get committed.

### 3. Build and run

```bash
mvn clean package
java -jar target/ai-powered-exam-system.jar
```

(`mvn package` uses the shade plugin to bundle the MySQL JDBC driver into one runnable jar.)

### 4. Log in

- As **admin / Admin@123** → create exams, add questions, review results & insights.
- Register a new account from the login screen to try the **student** flow → take an exam, watch the timer, get an instant score with AI feedback.

---

## How the negative-marking engine works

Every exam stores its own `positive_marks` and `negative_marks`. At submission time, `ScoringEngine.grade()` walks every question once:

- Correct answer → `+positiveMarks`
- Wrong answer → `-negativeMarks`
- Skipped → `0`

Because the scheme lives on the `Exam` row instead of being hard-coded, an admin can run one exam at `+1/-0` and another at `+2/-0.5` with zero code changes — this is the "flexible, reusable assessment model" from the project brief.

## How the AI insights work

`InsightEngine` is a deliberately transparent, rule-based system (not a black-box ML model) that looks at:

- overall percentage and accuracy-on-attempted
- how much of the exam was actually attempted (pacing)
- whether the attempt was auto-submitted by the timer
- how many focus-loss (tab-switch) events were logged

...and turns those signals into plain-language feedback, instantly, entirely offline. Admins get an aggregated version across all attempts at an exam (class average, auto-submit rate, integrity trends) to spot systemic issues.

---

## Security notes

- Passwords are never stored or compared in plaintext.
- Each user has a unique random salt; hashing uses 100,000 rounds of SHA-256 stretching.
- All SQL uses `PreparedStatement` — no string-concatenated queries, so the app is not vulnerable to SQL injection.
- `db.properties` (real credentials) is git-ignored; only the `.example` template is committed.

---

## Possible extensions

- Swap Swing for a web front end (Spring Boot + REST) while reusing the `dao`/`engine` layers as-is.
- Per-question, rather than per-exam, positive/negative marks.
- Export results to CSV/PDF from the admin panel.
- Replace `InsightEngine`'s heuristics with an actual ML model trained on historical attempts.

---

## License

MIT — see [LICENSE](LICENSE).
