package com.adarsh.workflow.servlet;

import com.adarsh.workflow.entity.User;
import com.adarsh.workflow.service.WorkflowEngineService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.time.LocalDate;

@WebServlet("/task-action")
public class TaskActionServlet extends HttpServlet {
    private final WorkflowEngineService service = new WorkflowEngineService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        User currentUser = (session != null) ? (User) session.getAttribute("currentUser") : null;
        if (currentUser == null) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }

        String action = req.getParameter("action");

        if ("create".equals(action) && "MANAGER".equals(currentUser.getRole())) {
            String title = req.getParameter("title");
            String description = req.getParameter("description");
            String priority = req.getParameter("priority");
            LocalDate dueDate = LocalDate.parse(req.getParameter("dueDate"));
            Long workflowId = Long.parseLong(req.getParameter("workflowId"));
            Long assigneeId = Long.parseLong(req.getParameter("assigneeId"));
            Long dependencyId = Long.parseLong(req.getParameter("dependencyId"));

            service.createTask(title, description, priority, dueDate, workflowId, assigneeId, dependencyId, currentUser);
            session.setAttribute("flashMsg", "Task created and assigned successfully!");
        } else if ("move".equals(action)) {
            Long taskId = Long.parseLong(req.getParameter("taskId"));
            String targetStatus = req.getParameter("targetStatus");
            String remarks = req.getParameter("remarks");

            String result = service.transitionTaskStatus(taskId, targetStatus, remarks, currentUser);
            if ("SUCCESS".equals(result)) {
                session.setAttribute("flashMsg", "Task moved to " + targetStatus + ".");
            } else {
                session.setAttribute("flashError", result);
            }
        }

        resp.sendRedirect(req.getContextPath() + "/dashboard");
    }
}