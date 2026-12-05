package services;
import models.AVLTree;
import models.LibraryItem;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

public class ItemService {
    private final AVLTree catalogTree;
    private final ItemDuplicateChecker duplicateChecker;
    private final ExecutorService executor;

    public ItemService(AVLTree catalogTree, ExecutorService executor) {
        this.catalogTree = catalogTree;
        this.duplicateChecker = new ItemDuplicateChecker(catalogTree);
        this.executor = executor;
    }

    // Result object returned to the servlet
    public static class AddItemResult {
        public final boolean success;
        public final String message;
        public final LibraryItem item;

        public AddItemResult(boolean success, String message, LibraryItem item) {
            this.success = success;
            this.message = message;
            this.item = item;
        }
    }

    // ===== SYNCHRONOUS VALIDATION =====
    public AddItemResult validateAndPrepareItem(
            String typeStr, String id, String title, String author,
            String publisher, String isbn, String genre, int year, int copies) {

        // Step 1: Required fields validation
        ItemValidator.ValidationResult idCheck = ItemValidator.validateId(id);
        if (!idCheck.valid) return new AddItemResult(false, idCheck.message, null);

        ItemValidator.ValidationResult titleCheck = 
            ItemValidator.validateRequired(title, "Title");
        if (!titleCheck.valid) return new AddItemResult(false, titleCheck.message, null);

        ItemValidator.ValidationResult authorCheck = 
            ItemValidator.validateRequired(author, "Author/Creator");
        if (!authorCheck.valid) return new AddItemResult(false, authorCheck.message, null);

        // Step 2: ISBN validation (not required for videos)
        if (!"VIDEO".equals(typeStr)) {
            ItemValidator.ValidationResult isbnCheck = ItemValidator.validateIsbn(isbn);
            if (!isbnCheck.valid) return new AddItemResult(false, isbnCheck.message, null);
        }

        // Step 3: Duplicate check
        if (duplicateChecker.isDuplicate(id, title)) {
            return new AddItemResult(false, 
                "An item with this ID or Title already exists.", null);
        }

        // Step 4: Determine item type
        LibraryItem.ItemType type = switch (typeStr) {
            case "BOOK" -> LibraryItem.ItemType.BOOK;
            case "JOURNAL" -> LibraryItem.ItemType.JOURNAL;
            case "VIDEO" -> LibraryItem.ItemType.VIDEO;
            default -> LibraryItem.ItemType.BOOK;
        };

        // Step 5: Create item object
        LibraryItem newItem = new LibraryItem(
                id.trim(), title.trim(), author.trim(),
                genre, year, type, copies
        );

        return new AddItemResult(true, "Item validated successfully.", newItem);
    }

    // ===== ASYNCHRONOUS INSERTION (Background Thread) =====
    public CompletableFuture<AddItemResult> saveItemAsync(LibraryItem item) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                // Simulate processing delay (e.g., database write + indexing)
                Thread.sleep(300);
                
                // Insert into AVL Tree
                catalogTree.insert(item);
                
                return new AddItemResult(true, 
                    "✅ Item added successfully: " + item.getTitle(), item);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return new AddItemResult(false, "Processing interrupted.", null);
            } catch (Exception e) {
                return new AddItemResult(false, "Error saving item: " + e.getMessage(), null);
            }
        }, executor);
    }
}
