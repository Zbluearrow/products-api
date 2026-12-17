package uk.ac.westminster.products_api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Customers", description = "Sample customer data (Tutorial 2)")
@RestController
@RequestMapping("/customers")

public class CustomerController {

    @Operation(summary = "Get a sample customer by ID",
               description = "Returns a fixed sample customer with the requested id. Responds 200 OK.")
    @GetMapping("/{id}")
    public Customer getById(@PathVariable Long id) {

        Address address = new Address(
                "115 New Cavendish Street", "London", "W1W 6UW");

        return new Customer(id, "Ada Lovelace",
                "ada@example.com", address);
    }
}