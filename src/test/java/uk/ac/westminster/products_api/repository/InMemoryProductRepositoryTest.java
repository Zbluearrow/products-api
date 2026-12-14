package uk.ac.westminster.products_api.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uk.ac.westminster.products_api.DigitalProduct;
import uk.ac.westminster.products_api.Product;

import static org.junit.jupiter.api.Assertions.*;

// No Mockito: the repository has no collaborators, so we create the real one.
class InMemoryProductRepositoryTest {

    private InMemoryProductRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryProductRepository(); // fresh for every test
    }

    @Test
    void shouldAssignIdWhenSavingNewProduct() {
        Product notes = new DigitalProduct(null, "Course notes", 4.99, "/dl/2", 1.1);

        Product saved = repository.save(notes);

        assertNotNull(saved.getId());
        assertSame(notes, repository.findById(saved.getId()).get());
    }

    @Test
    void shouldReturnEmptyWhenIdDoesNotExist() {
        assertTrue(repository.findById(999L).isEmpty());
    }

    @Test
    void shouldDeleteProduct() {
        Product saved = repository.save(
                new DigitalProduct(null, "Course notes", 4.99, "/dl/2", 1.1));
        int sizeBefore = repository.findAll().size();

        repository.delete(saved.getId());

        assertTrue(repository.findById(saved.getId()).isEmpty());
        assertEquals(sizeBefore - 1, repository.findAll().size());
    }
}
