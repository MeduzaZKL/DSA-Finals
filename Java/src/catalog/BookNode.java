package catalog;

public class BookNode {

    Book book;
    BookNode left;
    BookNode right;

    public BookNode(Book book) {
        this.book = book;
        left = null;
        right = null;
    }
}