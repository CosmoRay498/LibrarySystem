package main;
import auth.LoginService;
import auth.Session;
import auth.SignUpService;
import services.*;
import models.LibraryItem;
import java.util.concurrent.CompletableFuture;

public class WebAppDemo {
    public static void main(String[] args) {
        System.out.println("=".repeat(60));
        System.out.println("📚 STI College Library System — WEB BACKEND DEMO");
        System.out.println("=".repeat(60) + "\n");

        // 1. Setup Services
        CatalogService catalogService = new CatalogService();
        MaterialService materialService = new MaterialService(catalogService);
        AuthService authService = new AuthService();
        catalogService.initializeSampleData();
        System.out.println("✅ Catalog service initialized with sample data\n");

        // 2. Create & Login Admin
        System.out.println("--- Step 1: Admin Authentication ---");
        SignUpService.SignUpResult adminSignup = SignUpService.registerAdmin(
                "ADM-001",
                "Maria Librada",
                "admin@sti.edu.ph",
                "Library2026!",
                "Library2026!",
                "Full Access"
        );
        System.out.println(adminSignup.message);

        LoginService.LoginResult loginResult = 
                LoginService.authenticate("admin@sti.edu.ph", "Library2026!");
        System.out.println(loginResult.message + "\n");

        if (!loginResult.success) {
            System.out.println("❌ Login failed — exiting.");
            return;
        }

        // 3. Check Admin Permission (Async)
        System.out.println("--- Step 2: Permission Check ---");
        authService.requireAdminAsync().thenAccept(result -> {
            System.out.println(result.message + "\n");

            // 4. Load Catalog (Async)
            System.out.println("--- Step 3: Load Catalog — All Items, Sorted A→Z ---");
            CatalogService.CatalogQuery query = new CatalogService.CatalogQuery();
            query.type = "ALL";
            query.genre = "All";
            query.search = "";
            query.sortBy = "TITLE_ASC";
            query.page = 1;
            query.perPage = 10;

            catalogService.getCatalogAsync(query).thenAccept(catalog -> {
                System.out.println(catalog.message);
                System.out.println("Total items: " + catalog.totalCount);
                System.out.println("Pages: " + catalog.totalPages);
                System.out.println("\n" + String.format("%-6s %-35s %-20s %-6s %s",
                        "ID", "TITLE", "AUTHOR", "YEAR", "AVAIL"));
                System.out.println("-".repeat(75));
                for (LibraryItem item : catalog.items) {
                    String avail = item.getAvailableCopies() == -1 ? "Digital" :
                            String.valueOf(item.getAvailableCopies());
                    System.out.println(String.format("%-6s %-35s %-20s %-6d %s",
                            item.getId(),
                            item.getTitle(),
                            item.getAuthor(),
                            item.getYear(),
                            avail));
                }
                System.out.println();

                // 5. Filter: Show Books Only
                System.out.println("--- Step 4: Filter — Books Only ---");
                CatalogService.CatalogQuery bookQuery = new CatalogService.CatalogQuery();
                bookQuery.type = "BOOK";
                bookQuery.genre = "All";
                bookQuery.sortBy = "TITLE_ASC";

                catalogService.getCatalogAsync(bookQuery).thenAccept(books -> {
                    System.out.println(books.message);
                    for (LibraryItem b : books.items) {
                        System.out.println("  📕 " + b.getTitle() + " — " + b.getAuthor());
                    }
                    System.out.println();

                    // 6. Search by Keyword
                    System.out.println("--- Step 5: Search — Keyword: 'Java' ---");
                    catalogService.searchByTitleAsync("Java").thenAccept(results -> {
                        System.out.println("Found " + results.size() + " result(s):");
                        for (LibraryItem r : results) {
                            System.out.println("  🔍 " + r.getId() + " — " + r.getTitle());
                        }
                        System.out.println();

                        // 7. Add New Item
                        System.out.println("--- Step 6: Add New Item ---");
                        MaterialService.NewItemRequest newBook = new MaterialService.NewItemRequest();
                        newBook.id = "B004";
                        newBook.title = "Web Development Essentials";
                        newBook.author = "Chris Smith";
                        newBook.genre = "Computer Science";
                        newBook.year = 2025;
                        newBook.type = "BOOK";
                        newBook.availableCopies = 6;

                        materialService.addItemAsync(newBook).thenAccept(addResult -> {
                            System.out.println(addResult.message);
                            if (addResult.success) {
                                System.out.println("Redirect to: " + addResult.redirectUrl);
                            }
                            System.out.println("\n--- Step 7: Logout ---");
                            System.out.println(LoginService.logout());
                            System.out.println("\n✅ Demo Complete — All async operations finished!");
                        }).join(); // wait for addItem
                    }).join(); // wait for search
                }).join(); // wait for books filter
            }).join(); // wait for catalog
        }).join(); // wait for permission check
    }
}
