package dto;
import models.LibraryItem;
import java.util.List;

// Response for catalog listing
public class CatalogResponse {
    public boolean success;
    public String message;
    public List<LibraryItem> data;
    public PaginationInfo pagination;

    public static class PaginationInfo {
        public int page;
        public int perPage;
        public int totalItems;
        public int totalPages;
    }
}