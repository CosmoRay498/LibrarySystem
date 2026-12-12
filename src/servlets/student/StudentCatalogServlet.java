package servlets.student;

import com.google.gson.Gson;
import dto.CatalogResponse;
import models.LibraryItem;
import models.User;
import services.CatalogService;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

@WebServlet("/student/catalog")
public class StudentCatalogServlet extends HttpServlet {
    private static final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        Object value = session == null ? null : session.getAttribute("currentUser");
        if (!(value instanceof User) || !"Student".equals(((User) value).getRole())) {
            resp.sendRedirect(req.getContextPath() + "/web/login.html");
            return;
        }

        String type = req.getParameter("type");
        String genre = req.getParameter("genre");
        String keyword = req.getParameter("search");
        String sortBy = req.getParameter("sort");
        if (type == null || "All".equals(type)) type = "All";
        if (genre == null) genre = "All";
        if (sortBy == null) sortBy = "title-asc";

        List<LibraryItem> items = CatalogService.getFilteredCatalog(type, genre, keyword, sortBy);
        CatalogResponse response = new CatalogResponse();
        response.success = true;
        response.message = "Catalog loaded";
        response.data = items;
        CatalogResponse.PaginationInfo page = new CatalogResponse.PaginationInfo();
        page.page = 1;
        page.perPage = items.size();
        page.totalItems = items.size();
        page.totalPages = items.isEmpty() ? 0 : 1;
        response.pagination = page;

        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write(gson.toJson(response));
    }
}
