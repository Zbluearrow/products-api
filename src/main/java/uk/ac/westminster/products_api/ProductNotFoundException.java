package uk.ac.westminster.products_api;

// Thrown by the service when no product has the requested id.
public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(Long id) {
        super("Product with id " + id + " not found");
    }
}
