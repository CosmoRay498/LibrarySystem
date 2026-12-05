package services;
import models.LibraryItem;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class MaterialService {

    private final CatalogService catalogService;

    public MaterialService(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    // === Result wrapper ===
    public static class AddResult {
        public boolean success;
        public String message;
        public String itemId;
        public String redirectUrl;

        public AddResult(boolean success, String message, String itemId) {
            this.success = success;
            this.message = message;
            this.itemId = itemId;
            this.redirectUrl = "/admin/catalog?highlight=" + itemId;
        }
    }

    // === Add Item DTO ===
    public static class NewItemRequest {
        public String id;
        public String title;
        public String author;
        public String genre;
        public int year;
        public String type; // "BOOK", "JOURNAL", "VIDEO"
        public int availableCopies;
    }

    // === ASYNC: Add new item ===
    public CompletableFuture<AddResult> addItemAsync(NewItemRequest request) {
        return CompletableFuture.supplyAsync(() -> {
            // 1. Required fields validation
            if (isBlank(request.id) || isBlank(request.title) || isBlank(request.author)) {
                return new AddResult(false, "❌ ID, Title, and Author are required.", null);
            }

            // 2. Check for duplicate ID
            if (catalogService.getItemById(request.id) != null) {
                return new AddResult(false,
                        "❌ Item ID '" + request.id + "' already exists.", request.id);
            }

            // 3. Validate type
            LibraryItem.ItemType itemType;
            try {
                itemType = LibraryItem.ItemType.valueOf(request.type);
            } catch (IllegalArgumentException e) {
                return new AddResult(false, "❌ Invalid item type: " + request.type, null);
            }

            // 4. Year range validation
            if (request.year < 1900 || request.year > 2100) {
                return new AddResult(false, "❌ Year must be between 1900 and 2100.", null);
            }

            // 5. Create and insert
            LibraryItem newItem = new LibraryItem(
                    request.id,
                    request.title.trim(),
                    request.author.trim(),
                    request.genre != null ? request.genre : "Uncategorized",
                    request.year,
                    itemType,
                    request.availableCopies
            );

            catalogService.getTree().insert(newItem);

            return new AddResult(true,
                    "✅ Item added successfully: \"" + newItem.getTitle() + "\"",
                    newItem.getId());
        });
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
