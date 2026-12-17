package uk.ac.westminster.products_api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Week 1 stretch task controller.
 *   GET /info -> a short description of the application
 */

@Tag(name = "Status", description = "Simple endpoints for checking the API is running")
@RestController
public class InfoController {

    @Operation(summary = "Describe the application")
    @GetMapping("/info")
    public String info(){
        return "Products API - a Spring Boot REST application for 5COSC019W Object Oriented Programming";
    }

}
