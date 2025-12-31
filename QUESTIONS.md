# Questions

Here we have 3 questions related to the code base for you to answer. It is not about right or wrong, but more about what's the reasoning behind your decisions.

1. In this code base, we have some different implementation strategies when it comes to database access layer and manipulation. If you would maintain this code base, would you refactor any of those? Why?

**Answer:**
```txt
Yes, I would refactor the Store module to use the Repository pattern, aligning it with the Warehouse implementation to ensure architectural consistency.

This change decouples the domain model from persistence details, preventing database concerns from leaking into business logic. Crucially, it significantly improves testability, as repositories can be easily injected and mocked, whereas Active Record's static methods are difficult to isolate in unit tests. Standardizing on one pattern simplifies maintenance and reduces cognitive load for developers navigating the codebase.
```
----
2. When it comes to API spec and endpoints handlers, we have an Open API yaml file for the `Warehouse` API from which we generate code, but for the other endpoints - `Product` and `Store` - we just coded directly everything. What would be your thoughts about what are the pros and cons of each approach and what would be your choice?

**Answer:**
```txt
The Contract-First approach (OpenAPI YAML generation, used for Warehouse) prioritizes clear communication and stability. It allows frontend and backend teams to work in parallel, ensures the implementation strictly matches the spec, and generates standardized documentation automatically. However, it introduces overhead in managing the YAML file and build tools.

The Code-First approach (Direct coding, used for Store & Product) allows for faster initial development and rapid iteration since you only maintain Java code. The downside is that documentation (e.g., Swagger UI) is generated after the fact, risking outdated specs and accidental breaking changes for API consumers.

Choice: I would standardize on Contract-First (OpenAPI) for all modules. In a microservices or distributed environment, the strict contract guarantees stability for downstream consumers and forces disciplined API design, which outweighs the initial setup cost.
```