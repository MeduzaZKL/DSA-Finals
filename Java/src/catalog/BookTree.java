package catalog;

public class BookTree {

    private BookNode root;
    private int size;

    public BookTree() {
        root = null;
        size = 0;
    }

    // INSERT BOOK
    public void insert(Book book) {
        root = insertRecursive(root, book);
        size++;
    }

    private BookNode insertRecursive(BookNode node, Book book) {

        if (node == null) {
            return new BookNode(book);
        }

        if (book.getYear() < node.book.getYear()) {
            node.left = insertRecursive(node.left, book);
        } else {
            node.right = insertRecursive(node.right, book);
        }

        return node;
    }

    // SEARCH BY YEAR
    public BookArray searchByYear(int year) {
        BookArray results = new BookArray();
        searchYearRecursive(root, year, results);
        return results;
    }

    private void searchYearRecursive(
            BookNode node, int year, BookArray results) {

        if (node == null) return;

        if (year <= node.book.getYear()) {
            searchYearRecursive(node.left, year, results);
        }

        if (node.book.getYear() == year) {
            results.add(node.book);
        }

        if (year >= node.book.getYear()) {
            searchYearRecursive(node.right, year, results);
        }
    }

    // FILTER BY YEAR RANGE
    public BookArray filterByYearRange(int minYear, int maxYear) {

        BookArray results = new BookArray();

        if (minYear > maxYear) return results;

        filterRecursive(root, minYear, maxYear, results);

        return results;
    }

    private void filterRecursive(
            BookNode node, int minYear,
            int maxYear, BookArray results) {

        if (node == null) return;

        if (node.book.getYear() >= minYear) {
            filterRecursive(node.left, minYear, maxYear, results);
        }

        if (node.book.getYear() >= minYear
                && node.book.getYear() <= maxYear) {
            results.add(node.book);
        }

        if (node.book.getYear() <= maxYear) {
            filterRecursive(node.right, minYear, maxYear, results);
        }
    }

    // SEARCH BY TITLE, AUTHOR, OR SUBJECT
    public BookArray searchBooks(String query) {

        BookArray results = new BookArray();

        if (query == null || query.trim().isEmpty()) {
            return results;
        }

        searchTextRecursive(
                root, query.trim().toLowerCase(), results);

        return results;
    }

    private void searchTextRecursive(
            BookNode node, String query, BookArray results) {

        if (node == null) return;

        Book book = node.book;

        if (book.getTitle().toLowerCase().contains(query)
                || book.getAuthor().toLowerCase().contains(query)
                || book.getSubject().toLowerCase().contains(query)
                || book.getIsbn().toLowerCase().contains(query)) {

            results.add(book);
        }

        searchTextRecursive(node.left, query, results);
        searchTextRecursive(node.right, query, results);
    }

    // GET ALL BOOKS IN YEAR ORDER
    public BookArray getAllBooksSorted() {

        BookArray results = new BookArray();

        inorderTraversal(root, results);

        return results;
    }

    private void inorderTraversal(
            BookNode node, BookArray results) {

        if (node == null) return;

        inorderTraversal(node.left, results);

        results.add(node.book);

        inorderTraversal(node.right, results);
    }

    // REMOVE BOOK BY ISBN
    public boolean removeByIsbn(String isbn) {

        if (isbn == null || isbn.trim().isEmpty()) {
            return false;
        }

        BookArray allBooks = getAllBooksSorted();
        BookTree newTree = new BookTree();

        boolean removed = false;

        for (int i = 0; i < allBooks.size(); i++) {

            Book book = allBooks.get(i);

            if (!removed &&
                    book.getIsbn().equalsIgnoreCase(isbn.trim())) {

                removed = true;

            } else {

                newTree.insert(book);
            }
        }

        if (removed) {
            root = newTree.root;
            size = newTree.size;
        }

        return removed;
    }

    // GET TOTAL NUMBER OF BOOKS
    public int size() {
        return size;
    }
}
