package catalog;

public class BookHelper {

    private final BookTree catalog;

    public BookHelper() {
        catalog = new BookTree();
        SampleBooks();
    }
    
    private void SampleBooks() {
    	//Math
        add("Introduction to Algebra", "John Smith",
            "Mathematics", 2020, "ISBN-001");        
        add("Introduction to Algebra", "John Smith",
                "Mathematics", 2020, "ISBN-001");   
        add("Introduction to Algebra", "John Smith",
                "Mathematics", 2020, "ISBN-001");

        //Science
        add("Basic Biology", "Jane Doe",
            "Science", 2021, "ISBN-002");
        add("Basic Biology", "Jane Doe",
                "Science", 2021, "ISBN-002");
        add("Basic Biology", "Jane Doe",
                "Science", 2021, "ISBN-002");
    }
    
    private void add(String title, String author,
                     String subject, int year, String isbn) {

        catalog.insert(
            new Book(title, author, subject, year, isbn)
        );
    }

    public BookArray getBooksBySubject(String subject) {

        BookArray results = new BookArray();

        if (subject == null) {
            return results;
        }

        BookArray allBooks = catalog.getAllBooksSorted();

        for (int i = 0; i < allBooks.size(); i++) {

            Book book = allBooks.get(i);

            if (book.getSubject().equalsIgnoreCase(subject.trim())) {
                results.add(book);
            }
        }

        return results;
    }

    public BookArray searchBooks(String query) {
        return catalog.searchBooks(query);
    }

    public BookArray getBooksByYear(int year) {
        return catalog.searchByYear(year);
    }

    public BookArray getBooksByYearRange(int minYear, int maxYear) {
        return catalog.filterByYearRange(minYear, maxYear);
    }

    public BookArray getAllBooksSorted() {
        return catalog.getAllBooksSorted();
    }

    public int getCatalogSize() {
        return catalog.size();
    }
}