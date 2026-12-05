package servlets;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.google.gson.Gson;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import models.AVLTree;
import models.LibraryItem;

@WebServlet("/admin/catalog-data")
public class CatalogDataServlet extends HttpServlet {
    private AVLTree catalogTree;
    private Gson gson = new Gson();
    @Override
    public void init() throws ServletException {
        catalogTree = (AVLTree) getServletContext().getAttribute("catalogTree");
        if (catalogTree == null) {
            catalogTree = new AVLTree();
            getServletContext().setAttribute("catalogTree", catalogTree);
        }
    }
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        
        List<LibraryItem> items = catalogTree.getSortedItems();
        
        try (PrintWriter out = resp.getWriter()) {
            out.print(gson.toJson(items));
        }
    }
}
