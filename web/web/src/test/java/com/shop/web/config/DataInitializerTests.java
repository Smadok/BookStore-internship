package com.shop.web.config;

import com.shop.web.repository.BookRepository;
import com.shop.web.repository.CategoryRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import(DataInitializer.class)
@TestPropertySource(properties = "app.seed.enabled=true")
class DataInitializerTests {

    @Autowired
    private DataInitializer dataInitializer;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private BookRepository bookRepository;

    @Test
    void seedsEightCategoriesAndSixteenBooksIdempotently() {
        dataInitializer.run();
        long categoryCount = categoryRepository.count();
        long bookCount = bookRepository.count();

        assertThat(categoryCount).isEqualTo(8);
        assertThat(bookCount).isEqualTo(16);

        // Running again must not duplicate existing categories or books
        dataInitializer.run();
        assertThat(categoryRepository.count()).isEqualTo(categoryCount);
        assertThat(bookRepository.count()).isEqualTo(bookCount);
    }
}
