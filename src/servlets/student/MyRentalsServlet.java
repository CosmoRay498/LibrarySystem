package servlets.student;
import auth.Session;
import com.google.gson.Gson;
import dto.RentalListResponse;
import services.RentalService;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/student/my-rentals")
public class MyRentalsServlet extends HttpServlet {
    private static final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        
        if (!Session.isStudent()) {
            resp.sendRedirect(req.getContextPath() + "/web/login.html");
            return;
        }

        RentalListResponse response = RentalService.getStudentRentals();
        
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.getWriter().write(gson.toJson(response));
    }
}
