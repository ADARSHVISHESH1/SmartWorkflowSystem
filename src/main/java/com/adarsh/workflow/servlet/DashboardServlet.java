package com.adarsh.workflow.servlet;

import com.adarsh.workflow.entity.Task;
import com.adarsh.workflow.entity.User;
import com.adarsh.workflow.service.WorkflowEngineService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {
    private final WorkflowEngineService service = new WorkflowEngineService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        User currentUser = (session != null) ? (User) session.getAttribute("currentUser") : null;
        if (currentUser == null) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }

        List<Task> allTasks = service.getAllTasksWithSlaCheck();

        req.setAttribute("todoTasks", allTasks.stream().filter(t -> "TODO".equals(t.getStatus())).collect(Collectors.toList()));
        req.setAttribute("inProgressTasks", allTasks.stream().filter(t -> "IN_PROGRESS".equals(t.getStatus())).collect(Collectors.toList()));
        req.setAttribute("inReviewTasks", allTasks.stream().filter(t -> "IN_REVIEW".equals(t.getStatus())).collect(Collectors.toList()));
        req.setAttribute("doneTasks", allTasks.stream().filter(t -> "DONE".equals(t.getStatus())).collect(Collectors.toList()));

        req.setAttribute("allTasks", allTasks);
        req.setAttribute("workflows", service.getAllWorkflows());
        req.setAttribute("members", service.getAllMembers());
        req.setAttribute("historyLogs", service.getRecentHistory());
        req.setAttribute("overdueCount", allTasks.stream().filter(Task::isOverdue).count());

        req.getRequestDispatcher("dashboard.jsp").forward(req, resp);
    }
}