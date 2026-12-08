# Smart Workflow & Task Management System

A role-based Kanban workflow engine built with **Java 21**, **Jakarta EE 10 (Servlets/JSP)**, **Hibernate ORM 6.5 / JPA**, and **PostgreSQL**, deployed on **Apache Tomcat 10.1**.

## Core Engineering Features
- **Finite State-Machine Transitions:** Enforces strict lifecycle progression (`TODO` → `IN_PROGRESS` → `IN_REVIEW` → `DONE`) with `MANAGER`-only approval gates.
- **Self-Referencing Task Dependencies:** Uses a `@ManyToOne` self-join (`dependency_task_id`) on the `Task` entity to block dependent tasks from starting until prerequisite tasks reach `DONE`.
- **Dynamic Workload Balancing:** Queries active task counts per `MEMBER` via HQL (`findLeastBusyMember`) inside a single `EntityManager` transaction to auto-assign new tasks to the least-loaded developer.
- **Real-Time SLA Overdue Detection:** Uses JPA `@PrePersist` and `@PreUpdate` lifecycle callbacks alongside scheduled dashboard checks to flag past-due active tasks automatically.
- **Immutable Transition Audit Trail:** Logs every status change, actor, remark, and timestamp in `task_history`.

## Tech Stack
- **Language & Runtime:** Java 21, Maven
- **Web Tier:** Jakarta Servlet 6.0, JSP, JSTL, Bootstrap 5
- **Persistence:** Hibernate ORM 6.5.2, Jakarta Persistence (JPA), HQL
- **Database & Server:** PostgreSQL, Apache Tomcat 10.1

## Database Schema
- `users` (`user_id`, `name`, `email`, `password_hash`, `role`)
- `workflows` (`workflow_id`, `title`, `description`, `created_at`, `created_by`)
- `tasks` (`task_id`, `title`, `description`, `priority`, `status`, `due_date`, `is_overdue`, `workflow_id`, `assignee_id`, `dependency_task_id`)
- `task_history` (`history_id`, `task_id`, `changed_by`, `old_status`, `new_status`, `remarks`, `changed_at`)

## Setup & Local Execution
1. Create a PostgreSQL database named `smart_workflow_db`.
2. Update your PostgreSQL credentials in `src/main/resources/META-INF/persistence.xml`.
3. Build and deploy the WAR to **Apache Tomcat 10.1** (`mvn clean package` or **Run on Server** in Eclipse).
4. Open `http://localhost:8080/SmartWorkflowSystem/login.jsp` and use the one-click demo accounts (automatically seeds initial users, workflow, and tasks on first startup).