package uk.ac.westminster.products_api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/**
 * Week 1 starter controller.
 *   GET /hello   -> a simple greeting
 *   GET /goodbye -> a simple farewell
 *   GET /status  -> a status message including today's date
 */

@Tag(name = "Status", description = "Simple endpoints for checking the API is running")
@RestController
public class HelloController {

    @Operation(summary = "Return a greeting")
    @GetMapping("/hello")
    public String hello(){
        return "Hello from Spring Boot!";
    }

    @Operation(summary = "Return a farewell")
    @GetMapping("/goodbye")
    public String goodbye(){
        return "Goodbye from Spring Boot!";
    }

    @Operation(summary = "Report that the API is running, with today's date")
    @GetMapping("/status")
    public String status(){
        return "API is running - " + LocalDate.now().toString();
    }

}
