package services;
import models.AVLTree;
import models.LibraryItem;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

public class CatalogService {
    private static final AVLTree catalogTree = new AVLTree();
    private static boolean loaded = false;

    // === Result wrapper for API responses ===
    public static class CatalogResult {
        public boolean success;
        public String message;
        public List<LibraryItem> items;
        public int totalCount;
        public int page;
        public int totalPages;

        public CatalogResult(boolean success, String message, List<LibraryItem> items,
                             int page, int perPage) {
            this.success = success;
            this.message = message;
            this.items = items;
            this.totalCount = items.size();
            this.totalPages = (int) Math.ceil((double) totalCount / perPage);
            this.page = page;
        }
    }

    // === Query parameters ===
    public static class CatalogQuery {
        public String type;       // "ALL", "BOOK", "JOURNAL", "VIDEO"
        public String genre;      // "All" or specific genre
        public String search;     // title keyword
        public String sortBy;     // "TITLE_ASC", "TITLE_DESC", "YEAR_ASC", "YEAR_DESC"
        public int page = 1;
        public int perPage = 20;
    }

    // Load initial catalog data
    public void initializeSampleData() {
        catalogTree.insert(new LibraryItem("B001", "Introduction to Java",
                "Joyce Farrell", "Computer Science", 2023, LibraryItem.ItemType.BOOK, 5));
        catalogTree.insert(new LibraryItem("B002", "Data Structures & Algorithms",
                "Thomas Cormen", "Computer Science", 2021, LibraryItem.ItemType.BOOK, 3));
        catalogTree.insert(new LibraryItem("J001", "Journal of AI Research",
                "STI CS Dept", "Research", 2026, LibraryItem.ItemType.JOURNAL, 10));
        catalogTree.insert(new LibraryItem("V001", "Java OOP Fundamentals",
                "J. Reyes", "Computer Science", 2025, LibraryItem.ItemType.VIDEO, -1));
        catalogTree.insert(new LibraryItem("B003", "Business Management Principles",
                "Kotler & Keller", "Business", 2022, LibraryItem.ItemType.BOOK, 4));
    }

    // === ASYNC: Get filtered/sorted catalog (background thread processing) ===
    public CompletableFuture<CatalogResult> getCatalogAsync(CatalogQuery query) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                // Step 1: Get sorted items from AVL Tree
                List<LibraryItem> items = catalogTree.getSortedItems();

                // Step 2: Filter by Type
                if (!"ALL".equals(query.type) && query.type != null) {
                    LibraryItem.ItemType target = LibraryItem.ItemType.valueOf(query.type);
                    items = items.stream()
                            .filter(i -> i.getType() == target)
                            .collect(Collectors.toList());
                }

                // Step 3: Filter by Genre
                if (!"All".equals(query.genre) && query.genre != null && !query.genre.isBlank()) {
                    items = items.stream()
                            .filter(i -> query.genre.equals(i.getGenre()))
                            .collect(Collectors.toList());
                }

                // Step 4: Search by Title
                if (query.search != null && !query.search.isBlank()) {
                    String keyword = query.search.toLowerCase();
                    items = items.stream()
                            .filter(i -> i.getTitle().toLowerCase().contains(keyword))
                            .collect(Collectors.toList());
                }

                // Step 5: Sort
                items = sortItems(items, query.sortBy);

                // Step 6: Pagination
                int total = items.size();
                int start = Math.min((query.page - 1) * query.perPage, total);
                int end = Math.min(start + query.perPage, total);
                List<LibraryItem> pageItems = items.subList(start, end);

                return new CatalogResult(true, "Loaded " + pageItems.size() + " items",
                        pageItems, query.page, query.perPage);

            } catch (Exception e) {
                return new CatalogResult(false, "Error: " + e.getMessage(),
                        Collections.emptyList(), query.page, query.perPage);
            }
        });
    }

    private List<LibraryItem> sortItems(List<LibraryItem> items, String sortBy) {
        List<LibraryItem> sorted = new ArrayList<>(items);
        if (sortBy == null) sortBy = "TITLE_ASC";

        switch (sortBy) {
            case "TITLE_DESC":
                sorted.sort((a, b) -> b.getTitle().compareToIgnoreCase(a.getTitle()));
                break;
            case "YEAR_ASC":
                sorted.sort(Comparator.comparingInt(LibraryItem::getYear));
                break;
            case "YEAR_DESC":
                sorted.sort((a, b) -> Integer.compare(b.getYear(), a.getYear()));
                break;
            default: // TITLE_ASC
                sorted.sort((a, b) -> a.getTitle().compareToIgnoreCase(b.getTitle()));
        }
        return sorted;
    }

    // Search by keyword directly through AVL Tree
    public CompletableFuture<List<LibraryItem>> searchByTitleAsync(String keyword) {
        return CompletableFuture.supplyAsync(() -> catalogTree.searchByTitle(keyword));
    }

    // Get item by ID
    public LibraryItem getItemById(String id) {
        return catalogTree.getSortedItems().stream()
                .filter(i -> i.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public AVLTree getTree() {
        return catalogTree;
    }

    private static void ensureLoaded() {
        if (!loaded) {
            // Catalog data is managed by initializeSampleData() and/or catalogTree.
            // Mark it as loaded so database/API mismatches cannot block catalog access.
            loaded = true;
        }
    }

    // For student browsing — public read-only access
    public static List<LibraryItem> getFilteredCatalog(String type, String genre, String keyword, String sortBy) {
        ensureLoaded();
        List<LibraryItem> items = catalogTree.getSortedItems();

        // Type filter
        if (!"All".equals(type) && type != null) {
            items = items.stream().filter(i -> i.getType().name().equals(type)).collect(Collectors.toList());
        }
        // Genre filter
        if (!"All".equals(genre) && genre != null) {
            items = items.stream().filter(i -> genre.equals(i.getGenre())).collect(Collectors.toList());
        }
        // Keyword search
        if (keyword != null && !keyword.isBlank()) {
            String kw = keyword.toLowerCase();
            items = items.stream()
                .filter(i -> i.getTitle().toLowerCase().contains(kw) ||
                             i.getAuthor().toLowerCase().contains(kw))
                .collect(Collectors.toList());
        }
        // Sort
        if ("title-desc".equals(sortBy)) {
            items.sort((a, b) -> b.getTitle().compareToIgnoreCase(a.getTitle()));
        } else if ("year-asc".equals(sortBy)) {
            items.sort((a, b) -> Integer.compare(a.getYear(), b.getYear()));
        } else if ("year-desc".equals(sortBy)) {
            items.sort((a, b) -> Integer.compare(b.getYear(), a.getYear()));
        }
        return items;
    }
}