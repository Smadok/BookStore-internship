package com.shop.web.config;

import com.shop.web.models.Book;
import com.shop.web.models.Category;
import com.shop.web.repository.BookRepository;
import com.shop.web.repository.CategoryRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DataInitializer implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final BookRepository bookRepository;

    public DataInitializer(CategoryRepository categoryRepository, BookRepository bookRepository) {
        this.categoryRepository = categoryRepository;
        this.bookRepository = bookRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        Category fantasy = ensureCategory("Fantasy", coverUrl("9780547928227"));
        Category sciFi = ensureCategory("Science Fiction", coverUrl("9780441172719"));
        Category classics = ensureCategory("Classics", coverUrl("9780141439518"));
        Category technology = ensureCategory("Technology", coverUrl("9780132350884"));
        Category mystery = ensureCategory("Mystery & Thriller", coverUrl("9780062693662"));
        Category history = ensureCategory("History", coverUrl("9780062316097"));
        Category selfDev = ensureCategory("Self-Development", coverUrl("9780735211292"));
        Category biography = ensureCategory("Biography", coverUrl("9781451648539"));

        ensureBook("The Hobbit", "J.R.R. Tolkien", 24.90, 12, coverUrl("9780547928227"), fantasy);
        ensureBook("Harry Potter and the Philosopher's Stone", "J.K. Rowling", 29.50, 8, coverUrl("9780747532699"), fantasy);

        ensureBook("Dune", "Frank Herbert", 32.00, 10, coverUrl("9780441172719"), sciFi);
        ensureBook("1984", "George Orwell", 18.90, 15, coverUrl("9780451524935"), sciFi);

        ensureBook("Pride and Prejudice", "Jane Austen", 16.50, 14, coverUrl("9780141439518"), classics);
        ensureBook("The Great Gatsby", "F. Scott Fitzgerald", 17.90, 11, coverUrl("9780743273565"), classics);

        ensureBook("Clean Code", "Robert C. Martin", 64.00, 6, coverUrl("9780132350884"), technology);
        ensureBook("The Pragmatic Programmer", "David Thomas & Andrew Hunt", 69.90, 5, coverUrl("9780135957059"), technology);

        ensureBook("Murder on the Orient Express", "Agatha Christie", 21.00, 9, coverUrl("9780062693662"), mystery);
        ensureBook("The Girl with the Dragon Tattoo", "Stieg Larsson", 26.50, 7, coverUrl("9780307454546"), mystery);

        ensureBook("Sapiens: A Brief History of Humankind", "Yuval Noah Harari", 38.00, 10, coverUrl("9780062316097"), history);
        ensureBook("The Guns of August", "Barbara W. Tuchman", 34.50, 6, coverUrl("9780345476098"), history);

        ensureBook("Atomic Habits", "James Clear", 31.00, 16, coverUrl("9780735211292"), selfDev);
        ensureBook("Deep Work", "Cal Newport", 28.90, 11, coverUrl("9781455586691"), selfDev);

        ensureBook("Steve Jobs", "Walter Isaacson", 36.00, 8, coverUrl("9781451648539"), biography);
        ensureBook("Educated", "Tara Westover", 27.50, 9, coverUrl("9780399590504"), biography);
    }

    private Category ensureCategory(String name, String photoUrl) {
        return categoryRepository.findByName(name).orElseGet(() -> {
            Category category = new Category();
            category.setName(name);
            category.setPhotoUrl(photoUrl);
            return categoryRepository.save(category);
        });
    }

    private void ensureBook(String title, String author, double price, int quantityAvailable,
                            String photoUrl, Category category) {
        if (bookRepository.existsByTitle(title)) {
            return;
        }
        Book book = new Book();
        book.setTitle(title);
        book.setAuthor(author);
        book.setPrice(price);
        book.setQuantityAvailable(quantityAvailable);
        book.setPhotoUrl(photoUrl);
        book.setCategory(category);
        bookRepository.save(book);
    }

    private String coverUrl(String isbn) {
        return "https://covers.openlibrary.org/b/isbn/" + isbn + "-L.jpg";
    }
}
