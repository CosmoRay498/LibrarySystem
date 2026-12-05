package servlets;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import models.AVLTree;
import models.LibraryItem;
import services.ItemService;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

@WebServlet("/admin/add-item")
public class AddItemServlet extends HttpServlet {

    private ItemService itemService;

    @Override
    public void init() throws ServletException {
        // Get shared resources from ServletContext
        AVLTree catalogTree = (AVLTree) getServletContext().getAttribute("catalogTree");
        ExecutorService executor = (ExecutorService) getServletContext().getAttribute("executorService");
        
        if (catalogTree == null) {
            catalogTree = new AVLTree();
            getServletContext().setAttribute("catalogTree", catalogTree);
        }
        
        itemService = new ItemService(catalogTree, executor);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // Serve the add-item form page
        resp.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = resp.getWriter()) {
            out.println("<!DOCTYPE html>");
            out.println("<html><head><title>Add New Item — STI Library</title>");
            out.println("<style>/* basic styling */</style></head>");
            out.println("<body><h1>➕ Add New Library Item</h1>");
            out.println("<form method='POST' action='add-item'>");
            out.println("<p>Type: " +
                "<select name='type'>" +
                "<option value='BOOK'>📕 Book</option>" +
                "<option value='JOURNAL'>📰 Journal</option>" +
                "<option value='VIDEO'>🎬 Video Tutorial</option></select></p>");
            out.println("<p>Item ID: <input type='text' name='id' required></p>");
            out.println("<p>Title: <input type='text' name='title' required></p>");
            out.println("<pAuthor: <input type='text' name='author' required></p>");
            out.println("<p>Publisher: <input type='text' name='publisher'></p>");
            out.println("<p>ISBN/ISSN: <input type='text' name='isbn'></p>");
            out.println("<p>Genre: <select name='genre'>" +
                "<option>Computer Science</option><option>Engineering</option>" +
                "<option>Business</option><option>Mathematics</option>" +
                "<option>Research & Thesis</option></select></p>");
            out.println("<p>Year: <input type='number' name='year' value='2026' min='1990' max='2030'></p>");
            out.println("<p>Copies (-1=Digital): <input type='number' name='copies' value='1' min='-1' max='100'></p>");
            out.println("<p><button type='submit'>✅ Save Item</button></p>");
            out.println("</form></body></html>");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setContentType("text/html;charset=UTF-8");
        PrintWriter out = resp.getWriter();

        try {
            // 1️⃣ Parse form parameters
            String type = req.getParameter("type");
            String id = req.getParameter("id");
            String title = req.getParameter("title");
            String author = req.getParameter("author");
            String publisher = req.getParameter("publisher");
            String isbn = req.getParameter("isbn");
            String genre = req.getParameter("genre");
            
            int year = Integer.parseInt(req.getParameter("year"));
            int copies = Integer.parseInt(req.getParameter("copies"));

            // 2️⃣ Validate (SYNCHRONOUS — on request thread)
            ItemService.AddItemResult validationResult = itemService.validateAndPrepareItem(
                    type, id, title, author, publisher, isbn, genre, year, copies);

            if (!validationResult.success) {
                out.println("<p style='color:red;'>❌ Error: " + validationResult.message + "</p>");
                out.println("<a href='add-item'>← Go back and fix</a>");
                return;
            }

            // 3️⃣ Save in BACKGROUND THREAD — don't block the response
            LibraryItem newItem = validationResult.item;
            CompletableFuture<ItemService.AddItemResult> future = 
                itemService.saveItemAsync(newItem);

            // Wait for completion (simplified — in production use async context or polling)
            ItemService.AddItemResult saveResult = future.get();

            if (saveResult.success) {
                out.println("<h2>✅ Item Added Successfully!</h2>");
                out.println("<p><strong>Title:</strong> " + newItem.getTitle() + "</p>");
                out.println("<p><strong>ID:</strong> " + newItem.getId() + "</p>");
                out.println("<p><strong>Type:</strong> " + newItem.getType() + "</p>");
                out.println("<p><strong>Available:</strong> " + 
                    (newItem.getAvailableCopies() == -1 ? "Digital" : newItem.getAvailableCopies()) + "</p>");
                out.println("<p><a href='catalog'>← View Catalog</a> | " +
                    "<a href='add-item'>➕ Add Another Item</a></p>");
            } else {
                out.println("<p style='color:red;'>❌ " + saveResult.message + "</p>");
                out.println("<a href='add-item'>← Try Again</a>");
            }

        } catch (NumberFormatException e) {
            out.println("<p style='color:red;'>❌ Invalid number format for Year or Copies.</p>");
            out.println("<a href='add-item'>← Go back</a>");
        } catch (Exception e) {
            out.println("<p style='color:red;'>❌ Server Error: " + e.getMessage() + "</p>");
            e.printStackTrace(out);
        }
    }
}
