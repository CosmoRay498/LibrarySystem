package servlets.student;
import auth.Session;
import com.google.gson.Gson;
import dto.StudentProfileResponse;
import services.StudentProfileService;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/student/profile")
public class StudentProfileServlet extends HttpServlet {
    private static final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        
        if (!Session.isStudent()) {
            resp.sendRedirect(req.getContextPath() + "/web/login.html");
            return;
        }

        StudentProfileResponse profile = StudentProfileService.getProfile();
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.getWriter().write(gson.toJson(profile));
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        
        if (!Session.isStudent()) {
            resp.sendRedirect(req.getContextPath() + "/web/login.html");
            return;
        }

        String action = req.getParameter("action");
        StudentProfileResponse result;

        if ("updateInfo".equals(action)) {
            String newName = req.getParameter("fullName");
            String newEmail = req.getParameter("email");
            result = StudentProfileService.updateNameAndEmail(newName, newEmail);
        } else if ("changePassword".equals(action)) {
            String current = req.getParameter("currentPassword");
            String newPass = req.getParameter("newPassword");
            String confirm = req.getParameter("confirmPassword");
            result = StudentProfileService.changePassword(current, newPass, confirm);
        } else {
            result = new StudentProfileResponse();
            result.setSuccess(false);
            result.setMessage("Invalid action");
        }

        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.getWriter().write(gson.toJson(result));
    }
}
