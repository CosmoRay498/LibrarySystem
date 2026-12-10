package servlets.student;

import auth.Session;
import com.google.gson.Gson;
import dto.CatalogResponse;
import models.LibraryItem;
import services.CatalogService;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/student/catalog")
public class StudentCatalogServlet extends HttpServlet {
    private static final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        
        if (!Session.isStudent()) {
            resp.sendRedirect(req.getContextPath() + "/web/login.html");
            return;
        }

        String type = req.getParameter("type");
        String genre = req.getParameter("genre");
        String keyword = req.getParameter("search");
        String sortBy = req.getParameter("sort");

        if (type == null) type = "All";
        if (genre == null) genre = "All";
        if (sortBy == null) sortBy = "title-asc";

        List<LibraryItem> items = CatalogService.getFilteredCatalog(type, genre, keyword, sortBy);

        CatalogResponse response = new CatalogResponse();
        response.setItems(items);
        response.setTotal(items.size());

        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.getWriter().write(gson.toJson(response));
    }
}
