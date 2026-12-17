# Architecture Notes — Tutorial 9

## Figures

| Figure | File | What it shows |
|---|---|---|
| 1 | `docs/images/swagger-summaries.png` | Swagger UI, every endpoint collapsed with its `@Operation` summary |
| 2 | `docs/images/swagger-get-by-id.png` | `GET /products/{id}` expanded: description, `id` parameter, 200 and 404 responses |
| 3 | `docs/diagrams/post-sequence.png` (source `post-sequence.puml`) | Sequence diagram for `POST /products` |
| 4 | `docs/diagrams/class-diagram.png` (source `class-diagram.puml`) | Class diagram (T11): all three layers, exception handling and the model hierarchy |
| 5 | `docs/diagrams/get-by-id-404-sequence.png` (source `get-by-id-404-sequence.puml`) | Unhappy path: `GET /products/99` ending in 404 Not Found |

`docs/diagrams/class-diagram.puml` replaces the older `docs/uml/ProductCatalogue.puml`, which still shows the
Tutorial 3 `ProductService` holding its own list.

## API documentation (Activity 1)

- Every endpoint in all four controllers has an `@Operation` summary, and every `ProductController` endpoint has a description.
- `GET /products/{id}`, `POST /products` and `DELETE /products/{id}` list their real responses with `@ApiResponse`,
  including the JSON error body that `GlobalExceptionHandler` returns.
- `springdoc.override-with-generic-response=false` stops springdoc adding the handler's 404 and 400 to every
  endpoint. Without it, Swagger UI said `GET /products` could return 404, which is not true.
- Status codes fixed first (Lecture 6): `POST /products` now returns **201 Created** (it returned 200) and
  `DELETE /products/{id}` returns **204 No Content** (it returned 200). `ProductControllerTest` checks both.
- Bug found while checking the descriptions: `POST /products` with `"price": -5` returned 201. Jackson builds a
  `DigitalProduct` through its constructor, and the `Product` constructor did not apply the rule that `setPrice` applies.
  Both now call `Product.validPrice`, so a negative price gives 400 Bad Request. This is tested by
  `DigitalProductTest.shouldRejectNegativePriceInConstructor` and `ProductControllerTest.shouldReturn400WhenPostedPriceIsNegative`.

## Layer audit (Activity 2)

All seven checks pass. The audit covered `ProductController`, `CustomerController`, `HelloController`,
`InfoController`, `ProductService`, `GlobalExceptionHandler` and the repository package.

- **A — Pass.** No controller has a repository field or calls a repository. `ProductController`'s only dependency is `ProductService`.
- **B — Pass.** `ProductService` has no `ResponseEntity`, `HttpStatus` or `org.springframework.http` import.
- **C — Pass.** Every `ProductController` method is one line that calls one service method, with no `if`.
  The price rule is in the model (`Product.validPrice`) and the not-found rule is in `ProductService.findById`.
- **D — Pass.** `ProductService.findById` and `deleteProduct` throw `ProductNotFoundException`. Only
  `GlobalExceptionHandler` turns it into 404 (and `IllegalArgumentException` into 400). No controller builds a status code itself.
- **E — Pass.** `ProductService`'s field and constructor parameter are both typed `ProductRepository` (the interface).
- **F — Pass.** There is no `new ProductService`, no `new InMemoryProductRepository` and no `@Autowired` in `src/main/java`. All wiring is constructor injection.
- **G — Pass.** `ProductController` and `ProductService` each hold one `private final` collaborator.
  `GlobalExceptionHandler` has no fields. `InMemoryProductRepository`'s `products` list and `nextId` counter are the stored data itself.

Note: `CustomerController` (Tutorial 2) builds a hard-coded `Customer` inside the controller, with no service or
repository. It breaks no check because there is no rule or storage in it, but it sits outside the layered design (see "Still to do").

## Sequence diagram trace — POST /products (Activity 3)

| # | Arrow | From | To | Label |
|---|---|---|---|---|
| 1 | Call | Client | ProductController | `POST /products {name, price, downloadUrl, fileSizeMB}` |
| 2 | Call | ProductController | ProductService | `addProduct(product)` |
| 3 | Call | ProductService | ProductRepository | `save(product)` |
| 4 | Return | ProductRepository | ProductService | `savedProduct (id assigned)` |
| 5 | Return | ProductService | ProductController | `savedProduct` |
| 6 | Return | ProductController | Client | `201 Created {id, name, price, ...}` |

Checked against the "four mistakes": every dashed return points back to its caller, no arrow skips a layer, every
arrow is labelled with a real method or value, and the last arrow says 201 Created (checked against the running app).
Caption for the report: *ProductRepository is implemented by InMemoryProductRepository.*

## Class diagram check (Activity 4)

- Model hierarchy: *Product* is abstract (italic). `DigitalProduct` and `PhysicalProduct` use solid lines with hollow triangles pointing at it.
- Interfaces: `«interface» Discountable` and `«interface» ProductRepository`, realised with dashed lines and hollow triangles.
- Layers: `«RestController» ProductController`, `«Service» ProductService`, `«Repository» InMemoryProductRepository` and `«RestControllerAdvice» GlobalExceptionHandler`.
- Dependencies: association (solid line, open arrowhead) from controller to service, and from service to the **interface**, not the concrete class.
- Exception: `ProductNotFoundException` inherits from `RuntimeException`, with dashed «throws» (from the service) and «handles» (from the handler) arrows.
- Members: every field and method shown was checked against the code. Getters and setters for `id` and `name`, and the subclass constructors, are left out (stated in a note).

## Architecture rationale (Activity 5)

### 1. Name the architecture
The application uses a three-layer architecture. `ProductController` only maps HTTP requests to service calls and
status codes. `ProductService` holds the business rules, such as throwing `ProductNotFoundException` for an unknown id.
`InMemoryProductRepository` stores products behind the `ProductRepository` interface. `GlobalExceptionHandler` turns
exceptions into 404 and 400 responses.

### 2. Justify it with a quality
Because `ProductService` receives a `ProductRepository` through its constructor (Dependency Injection) and never names
`InMemoryProductRepository` (Repository pattern), coupling between business rules and storage is low. Cohesion is
high: each class has one reason to change, whether that is HTTP mapping, rules or storage.

### 3. Show the evidence
Figure 3, the sequence diagram for `POST /products`, shows each call moving down exactly one layer. Figure 4 shows
the service depending on the interface. `ProductServiceTest` replaces the repository with a Mockito mock and
`ProductControllerTest` replaces the service, so each layer is tested on its own. All seven checks in the layer audit above pass.

### 4. State the trade-off
Storage is in-memory by design, to keep the scope on object-oriented design. The cost is that every product added
through the API is lost on restart, and the unsynchronised `ArrayList` and `nextId` counter mean the application
cannot safely run as several instances or under concurrent writes. Moving to a database would require one new
`ProductRepository` implementation; `ProductService` and `ProductController` would not change.

## Coursework self-audit (Activity 6)

| LO | Evidence | Status |
|---|---|---|
| LO1 | Private fields in `Product`; price validated in `Product.validPrice` (used by constructor and `setPrice`); discount range in `DigitalProduct.applyDiscount`. Abstract `Product` with `DigitalProduct` and `PhysicalProduct`. `getSummary()` overridden and called through `List<Product>` in `ProductService.getAllSummaries`. Interfaces `Discountable` and `ProductRepository`. | Done |
| LO2 | 200 / 201 / 204 / 404 (and 400) checked in `ProductControllerTest` and in Swagger (Figures 1–2). `@RestControllerAdvice GlobalExceptionHandler`. Constructor injection everywhere (audit check F). | Done |
| LO3 | Layer audit above, with no violations. `ProductRepository` interface. 27 passing tests: Mockito in `ProductServiceTest`, `@WebMvcTest` in `ProductControllerTest`. | Done |
| LO4 | Architecture rationale above, with trade-off. `TESTING-NOTES.md` from Tutorial 8. Sustainability and ethics points still to write (Lecture 10). | Rationale done; sustainability/ethics **Missing** |
| LO5 | Class diagram (Figure 4), sequence diagrams (Figures 3 and 5), Swagger screenshots (Figures 1–2), Git history by tutorial. AI-use notes not yet written. | Diagrams done; AI-use notes **Missing** |

## Still to do

1. **Write the AI-use notes for Tutorial 9** — which tool, what was asked, what was checked and changed. *By 2026-12-20.*
2. **Decide on `CustomerController`**: either move its sample data behind a `CustomerService` and repository, or remove it, so that every controller follows the three layers. *By 2026-12-23.*
3. **Sustainability and ethics points** for the report, after Lecture 10. *By 2027-01-06.*

Question for the tutor: `POST /products` accepts only `DigitalProduct`, because `Product` is abstract. Is that
acceptable for the coursework, or should I add `@JsonTypeInfo` so a `PhysicalProduct` can be created too?
