package servlets.student;

import auth.Session;
import models.Student;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/student/dashboard")
public class DashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        
        // Check student session
        if (!Session.isStudent()) {
            resp.sendRedirect(req.getContextPath() + "/web/login.html");
            return;
        }

        Student student = (Student) Session.getInstance().getCurrentUser();
        req.setAttribute("fullName", student.getFullName());
        req.setAttribute("department", student.getDepartment());
        req.setAttribute("yearLevel", student.getYearLevel());

        req.getRequestDispatcher("/web/student/dashboard.html").forward(req, resp);
    }
}
