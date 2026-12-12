package dashboard;

/**
 * Catalog operations are centralized here. All catalog storage and result
 * storage use the manually implemented BookArray.
 */
public class BookHelper {
    private final BookArray catalog;

    public BookHelper() {
        catalog = new BookArray();
        populateSampleBooks();
    }

    private void populateSampleBooks() {
        // Mathematics
        add("Algebra Essentials", "John H. Saxon", "Mathematics", 2018, "978-0000000001");
        add("Geometry: A Comprehensive Course", "Dan Pedoe", "Mathematics", 2015, "978-0000000002");
        add("The Joy of x", "Steven Strogatz", "Mathematics", 2012, "978-0000000003");

        // Science
        add("A Brief History of Time", "Stephen Hawking", "Science", 1988, "978-0000000004");
        add("The Science Book", "DK", "Science", 2014, "978-0000000005");
        add("Biology: The Unity and Diversity of Life", "Cecie Starr", "Science", 2016, "978-0000000006");

        // English
        add("The Elements of Style", "William Strunk Jr. and E. B. White", "English", 1999, "978-0000000007");
        add("Practical English Usage", "Michael Swan", "English", 2016, "978-0000000008");
        add("English Grammar in Use", "Raymond Murphy", "English", 2019, "978-0000000009");

        // Filipino
        add("Noli Me Tangere", "Jose Rizal", "Filipino", 1887, "978-0000000010");
        add("El Filibusterismo", "Jose Rizal", "Filipino", 1891, "978-0000000011");
        add("Florante at Laura", "Francisco Balagtas", "Filipino", 1838, "978-0000000012");

        // Social Studies
        add("Guns, Germs, and Steel", "Jared Diamond", "Social Studies", 1997, "978-0000000013");
        add("The Philippine Islands", "Blair and Robertson", "Social Studies", 1903, "978-0000000014");
        add("A Little History of the World", "E. H. Gombrich", "Social Studies", 2005, "978-0000000015");

        // Arts and Humanities
        add("The Story of Art", "E. H. Gombrich", "Arts and Humanities", 1950, "978-0000000016");
        add("Ways of Seeing", "John Berger", "Arts and Humanities", 1972, "978-0000000017");
        add("The Art Book", "Phaidon Editors", "Arts and Humanities", 1994, "978-0000000018");

        // Technical & Vocational Education
        add("The Welding Handbook", "American Welding Society", "Technical & Vocational Education", 2015, "978-0000000019");
        add("Basic Electrical Installation Work", "Trevor Linsley", "Technical & Vocational Education", 2011, "978-0000000020");
        add("Automotive Technology", "James D. Halderman", "Technical & Vocational Education", 2018, "978-0000000021");

        // Technology and Computer Studies
        add("Computer Science: An Overview", "J. Glenn Brookshear", "Technology and Computer Studies", 2018, "978-0000000022");
        add("Clean Code", "Robert C. Martin", "Technology and Computer Studies", 2008, "978-0000000023");
        add("Introduction to Algorithms", "Thomas H. Cormen et al.", "Technology and Computer Studies", 2009, "978-0000000024");
    }

    private void add(String title, String author, String subject, int year, String isbn) {
        catalog.add(new Book(title, author, subject, year, isbn));
    }

    public BookArray getBooksBySubject(String subject) {
        BookArray matches = new BookArray();
        if (subject == null) return matches;

        for (int i = 0; i < catalog.size(); i++) {
            Book book = catalog.get(i);
            if (book.getSubject().equalsIgnoreCase(subject.trim())) {
                matches.add(book);
            }
        }
        return matches;
    }

    /**
     * Case-insensitive partial search across title, author, and subject.
     */
    public BookArray searchBooks(String query) {
        BookArray matches = new BookArray();
        if (query == null || query.trim().isEmpty()) return matches;

        String term = query.trim().toLowerCase();
        for (int i = 0; i < catalog.size(); i++) {
            Book book = catalog.get(i);
            if (book.getTitle().toLowerCase().contains(term)
                    || book.getAuthor().toLowerCase().contains(term)
                    || book.getSubject().toLowerCase().contains(term)) {
                matches.add(book);
            }
        }
        return matches;
    }

    public int getCatalogSize() {
        return catalog.size();
    }
}
