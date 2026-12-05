package services;
import models.AVLTree;
import models.LibraryItem;

public class ItemDuplicateChecker {
    private final AVLTree catalogTree;

    public ItemDuplicateChecker(AVLTree catalogTree) {
        this.catalogTree = catalogTree;
    }

    public boolean isDuplicate(String newId, String newTitle) {
        return catalogTree.getSortedItems().stream()
                .anyMatch(item ->
                    item.getId().equalsIgnoreCase(newId) ||
                    item.getTitle().equalsIgnoreCase(newTitle));
    }
}