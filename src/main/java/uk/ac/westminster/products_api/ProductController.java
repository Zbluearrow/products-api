package uk.ac.westminster.products_api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Products", description = "Browse, search, add and remove products in the catalogue")
@RestController
public class ProductController {

    // Example error bodies for Swagger UI, matching what GlobalExceptionHandler returns.
    private static final String NOT_FOUND_EXAMPLE =
            "{\"status\": 404, \"error\": \"Not Found\", \"message\": \"Product with id 99 not found\"}";
    private static final String BAD_REQUEST_EXAMPLE =
            "{\"status\": 400, \"error\": \"Bad Request\", \"message\": \"Price cannot be negative\"}";

    private final ProductService productService;

    // Spring creates the ProductService and hands it over through the constructor.
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @Operation(summary = "Get all products",
               description = "Returns every product in the catalogue, digital and physical. "
                       + "Responds 200 OK, with an empty list if there are no products.")
    @GetMapping("/products")
    public List<Product> getAllProducts() {
        return productService.findAll();
    }

    @Operation(summary = "Get a one-line summary of every product",
               description = "Returns one text line per product, built by each subclass's own "
                       + "getSummary(). Responds 200 OK.")
    @GetMapping("/products/summaries")
    public List<String> getSummaries() {
        return productService.getAllSummaries();
    }

    @Operation(summary = "Get a product by ID",
               description = "Returns one product. Responds 404 Not Found if no product has this id.")
    @ApiResponse(responseCode = "200", description = "Product found")
    @ApiResponse(responseCode = "404", description = "No product with this id",
                 content = @Content(mediaType = "application/json",
                                    examples = @ExampleObject(value = NOT_FOUND_EXAMPLE)))
    @GetMapping("/products/{id}")
    public Product getProductById(
            @Parameter(description = "Product id", example = "1") @PathVariable Long id) {
        return productService.findById(id); // 404 via GlobalExceptionHandler if missing
    }

    @Operation(summary = "Search products by name",
               description = "Returns every product whose name contains the given text "
                       + "(case-sensitive). Responds 200 OK, with an empty list if nothing matches.")
    @GetMapping("/products/search")
    public List<Product> search(
            @Parameter(description = "Text the product name must contain", example = "Monitor")
            @RequestParam String name) {
        return productService.findByName(name);
    }

    @Operation(summary = "Add a new digital product",
               description = "Stores the product, assigns the next id and returns it. "
                       + "Responds 201 Created. Responds 400 Bad Request if the price is negative.")
    @ApiResponse(responseCode = "201", description = "Product created, with its new id")
    @ApiResponse(responseCode = "400", description = "Invalid product, for example a negative price",
                 content = @Content(mediaType = "application/json",
                                    examples = @ExampleObject(value = BAD_REQUEST_EXAMPLE)))
    @PostMapping("/products")
    @ResponseStatus(HttpStatus.CREATED)
    // Temporary: Product is abstract, so Jackson needs a concrete subclass to build from JSON.
    public Product addProduct(@RequestBody DigitalProduct product) {
        return productService.addProduct(product);
    }

    @Operation(summary = "Delete a product by ID",
               description = "Removes the product. Responds 204 No Content on success, "
                       + "or 404 Not Found if no product has this id.")
    @ApiResponse(responseCode = "204", description = "Product deleted")
    @ApiResponse(responseCode = "404", description = "No product with this id",
                 content = @Content(mediaType = "application/json",
                                    examples = @ExampleObject(value = NOT_FOUND_EXAMPLE)))
    @DeleteMapping("/products/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(
            @Parameter(description = "Product id", example = "1") @PathVariable Long id) {
        productService.deleteProduct(id);
    }
}
