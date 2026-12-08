package com.adarsh.workflow.service;

import com.adarsh.workflow.entity.*;
import com.adarsh.workflow.util.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

public class WorkflowEngineService {

    // 1. Seed initial demo users & workflow if DB is empty
    public void initializeSampleData() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Long userCount = em.createQuery("SELECT COUNT(u) FROM User u", Long.class).getSingleResult();
            if (userCount == 0) {
                em.getTransaction().begin();

                User manager = new User("Adarsh Vishesh", "manager@workflow.com", "admin123", "MANAGER");
                User dev1 = new User("Rohan Sharma", "rohan@workflow.com", "dev123", "MEMBER");
                User dev2 = new User("Priya Nair", "priya@workflow.com", "dev123", "MEMBER");

                em.persist(manager);
                em.persist(dev1);
                em.persist(dev2);

                Workflow wf = new Workflow("Q4 Core Banking API Release",
                        "End-to-end backend delivery with strict dependency & SLA gates.", manager);
                em.persist(wf);

                Task t1 = new Task();
                t1.setTitle("Design PostgreSQL Schema");
                t1.setDescription("Normalize accounts, ledger, and audit tables.");
                t1.setPriority("HIGH");
                t1.setStatus("DONE");
                t1.setDueDate(LocalDate.now().minusDays(1));
                t1.setWorkflow(wf);
                t1.setAssignee(dev1);
                em.persist(t1);

                Task t2 = new Task();
                t2.setTitle("Build Hibernate Entity & DAO Layer");
                t2.setDescription("Map JPA relationships and HQL queries.");
                t2.setPriority("CRITICAL");
                t2.setStatus("IN_PROGRESS");
                t2.setDueDate(LocalDate.now().minusDays(1)); // Intentionally overdue to showcase SLA alert
                t2.setWorkflow(wf);
                t2.setAssignee(dev1);
                t2.setDependencyTask(t1);
                em.persist(t2);

                Task t3 = new Task();
                t3.setTitle("Implement RBAC & JWT Filter");
                t3.setDescription("Depends on Entity & DAO layer completion.");
                t3.setPriority("HIGH");
                t3.setStatus("TODO");
                t3.setDueDate(LocalDate.now().plusDays(3));
                t3.setWorkflow(wf);
                t3.setAssignee(dev2);
                t3.setDependencyTask(t2); // Locked until t2 is DONE
                em.persist(t3);

                em.persist(new TaskHistory(t1, manager, "NEW", "DONE", "Initial schema approved"));
                em.persist(new TaskHistory(t2, dev1, "TODO", "IN_PROGRESS", "Started ORM mapping"));

                em.getTransaction().commit();
            }
        } finally {
            em.close();
        }
    }

    // 2. Authenticate User
    public User authenticate(String email, String password) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<User> q = em.createQuery(
                    "SELECT u FROM User u WHERE u.email = :email AND u.passwordHash = :pass", User.class);
            q.setParameter("email", email);
            q.setParameter("pass", password);
            List<User> list = q.getResultList();
            return list.isEmpty() ? null : list.get(0);
        } finally {
            em.close();
        }
    }

    // 3. Smart Workload Balancing: Find MEMBER with fewest active tasks
    public User findLeastBusyMember(EntityManager em) {
        List<User> members = em.createQuery(
                "SELECT u FROM User u WHERE u.role = 'MEMBER'", User.class).getResultList();

        return members.stream()
                .min(Comparator.comparingLong(m -> em.createQuery(
                        "SELECT COUNT(t) FROM Task t WHERE t.assignee = :user AND t.status != 'DONE'", Long.class)
                        .setParameter("user", m)
                        .getSingleResult()))
                .orElseThrow(() -> new IllegalStateException("No team members found"));
    }

    // 4. Create Task with Auto-Assignment (if assigneeId == 0)
    public void createTask(String title, String description, String priority, LocalDate dueDate,
                           Long workflowId, Long assigneeId, Long dependencyTaskId, User creator) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();

            Workflow wf = em.find(Workflow.class, workflowId);
            User assignee = (assigneeId == null || assigneeId == 0)
                    ? findLeastBusyMember(em)
                    : em.find(User.class, assigneeId);

            Task dependency = (dependencyTaskId != null && dependencyTaskId > 0)
                    ? em.find(Task.class, dependencyTaskId)
                    : null;

            Task task = new Task();
            task.setTitle(title);
            task.setDescription(description);
            task.setPriority(priority);
            task.setStatus("TODO");
            task.setDueDate(dueDate);
            task.setWorkflow(wf);
            task.setAssignee(assignee);
            task.setDependencyTask(dependency);

            em.persist(task);
            em.persist(new TaskHistory(task, creator, "NONE", "TODO",
                    "Assigned to " + assignee.getName() + (assigneeId == 0 ? " (Smart Auto-Balanced)" : "")));

            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    // 5. State Machine Transition with Dependency Lock & Audit History
    public String transitionTaskStatus(Long taskId, String targetStatus, String remarks, User actor) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Task task = em.find(Task.class, taskId);
            if (task == null) {
                em.getTransaction().rollback();
                return "Task not found.";
            }

            // Smart Dependency Lock check
            if (("IN_PROGRESS".equals(targetStatus) || "IN_REVIEW".equals(targetStatus) || "DONE".equals(targetStatus))
                    && task.getDependencyTask() != null
                    && !"DONE".equals(task.getDependencyTask().getStatus())) {
                em.getTransaction().rollback();
                return "Blocked! Complete prerequisite task '" + task.getDependencyTask().getTitle() + "' first.";
            }

            // Role rule: Only MANAGER can approve IN_REVIEW -> DONE
            if ("DONE".equals(targetStatus) && !"MANAGER".equals(actor.getRole())) {
                em.getTransaction().rollback();
                return "Only a MANAGER can approve and mark tasks as DONE.";
            }

            String oldStatus = task.getStatus();
            task.setStatus(targetStatus);
            em.merge(task);

            String note = (remarks == null || remarks.isBlank()) ? "Moved to " + targetStatus : remarks;
            em.persist(new TaskHistory(task, actor, oldStatus, targetStatus, note));

            em.getTransaction().commit();
            return "SUCCESS";
        } finally {
            em.close();
        }
    }

    // 6. Refresh SLA Overdue Flags & Fetch All Tasks
    public List<Task> getAllTasksWithSlaCheck() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            List<Task> tasks = em.createQuery(
                    "SELECT t FROM Task t ORDER BY t.overdue DESC, t.dueDate ASC", Task.class).getResultList();
            for (Task t : tasks) {
                boolean shouldBeOverdue = t.getDueDate() != null
                        && !"DONE".equals(t.getStatus())
                        && LocalDate.now().isAfter(t.getDueDate());
                if (t.isOverdue() != shouldBeOverdue) {
                    t.setOverdue(shouldBeOverdue);
                    em.merge(t);
                }
            }
            em.getTransaction().commit();
            return tasks;
        } finally {
            em.close();
        }
    }

    public List<Workflow> getAllWorkflows() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT w FROM Workflow w", Workflow.class).getResultList();
        } finally {
            em.close();
        }
    }

    public List<User> getAllMembers() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT u FROM User u WHERE u.role = 'MEMBER'", User.class).getResultList();
        } finally {
            em.close();
        }
    }

    public List<TaskHistory> getRecentHistory() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT h FROM TaskHistory h JOIN FETCH h.task ORDER BY h.changedAt DESC", TaskHistory.class)
                    .setMaxResults(15)
                    .getResultList();
        } finally {
            em.close();
        }
    }
}