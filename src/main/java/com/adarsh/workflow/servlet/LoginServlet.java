package com.adarsh.workflow.servlet;

import com.adarsh.workflow.entity.User;
import com.adarsh.workflow.service.WorkflowEngineService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private final WorkflowEngineService service = new WorkflowEngineService();

    @Override
    public void init() {
        service.initializeSampleData();
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String email = req.getParameter("email");
        String password = req.getParameter("password");

        User user = service.authenticate(email, password);
        if (user != null) {
            HttpSession session = req.getSession();
            session.setAttribute("currentUser", user);
            resp.sendRedirect(req.getContextPath() + "/dashboard");
        } else {
            req.setAttribute("error", "Invalid email or password.");
            req.getRequestDispatcher("login.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if ("true".equals(req.getParameter("logout"))) {
            HttpSession session = req.getSession(false);
            if (session != null) session.invalidate();
        }
        resp.sendRedirect(req.getContextPath() + "/login.jsp");
    }
}