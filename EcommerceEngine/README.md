Distributed E-Commerce Order Engine

Project Overview

This project is a command-line based simulation of a real-world e-commerce backend system. It models how modern platforms handle product inventory, multiple user interactions, order processing, and system failures in a controlled environment.

The goal of this system is not just to process orders, but to ensure **data consistency, fault tolerance, and reliability** even when failures or concurrent operations occur.

The application mimics backend behaviors such as stock reservation, transaction rollback, and event-driven processing, making it a simplified yet practical representation of distributed systems used in large-scale e-commerce platforms.


Features Implemented

1. Product & Inventory Management

* Add new products with unique IDs
* Prevent duplicate entries
* Maintain and update stock levels
* Display all available products
* Prevent negative stock conditions

2. Multi-User Cart System

* Separate carts for each user
* Add, remove, and update cart items
* Cart operations are synchronized with inventory
* Prevent adding items beyond available stock

3. Real-Time Stock Reservation

* Stock is reserved immediately when added to cart
* Stock is released when removed or on failure
* Helps avoid overselling scenarios

4. Concurrency Simulation

* Simulated concurrent access using controlled locking
* Ensures only valid operations succeed when multiple users access the same product

5. Order Placement Engine

* Converts cart into order
* Validates items and calculates total
* Ensures atomic execution (all steps succeed or none)
* Clears cart after successful order

6. Payment Simulation

* Randomized success/failure to mimic real payment gateways
* On failure, system automatically restores stock and cancels order

7. Transaction Rollback System

* If any step fails (e.g., payment), all previous steps are undone
* Ensures system consistency and no partial updates

8. Order State Management

* Tracks order lifecycle:

  * CREATED → PAID → CANCELLED / FAILED
  * Prevents invalid state transitions

9. Discount & Coupon Logic

* 10% discount for orders above ₹1000
* Additional discount for bulk quantity
* Structure supports coupon extension

10. Inventory Alert System

* Identifies low-stock products
* Prevents purchase when stock reaches zero

11. Order Management

* View all orders
* Track order status
* Filter based on state (basic support)

12. Order Cancellation

* Allows order cancellation
* Restores reserved stock
* Prevents duplicate cancellation

13. Return & Refund (Basic Simulation)

* Supports partial return logic (extendable)
* Updates inventory accordingly

14. Event-Driven Simulation

* Events like:

  * ORDER_CREATED
  * PAYMENT_SUCCESS
* Events are processed sequentially

15. Inventory Reservation Expiry (Conceptual)

* Reservation logic designed to support expiry (can be extended with timers)

16. Audit Logging System

* Maintains immutable logs for all major actions
* Helps in tracking system behavior

17. Fraud Detection System

* Flags users with frequent rapid orders
* Detects unusually high-value transactions

18. Failure Injection System

* Ability to simulate failures (e.g., payment failure mode)
* Tests system resilience

19. Idempotency Handling

* Prevents duplicate orders from repeated requests
* Ensures safe retry mechanism

20. Microservice-Oriented Design

* System divided into logical modules:

  * Inventory Manager
  * Cart Service
  * Order Engine
  * Payment Service
  * Fraud Service
  * Event Queue
  * Logger Service

* Promotes loose coupling and scalability

---

Design Approach

The system is designed with a **modular architecture** where each service is responsible for a specific function. Instead of tightly coupling everything together, the components interact in a controlled and structured way.

Key Design Principles

 **Separation of Concerns** → Each module handles a specific responsibility
 **Atomic Transactions** → Orders are processed fully or not at all
 **Consistency First** → Inventory and orders remain synchronized
 **Failure Handling** → Rollback ensures no data corruption
 **Extensibility** → New features can be added without major redesign

Although implemented in a single application, the structure reflects how real distributed systems are built.


Assumptions

* Data is stored in memory (no external database used)
* CLI is used to simulate backend operations
* Concurrency is simulated logically using synchronization
* Payment behavior is randomized for testing failure scenarios
* Event system is implemented as a queue for sequential processing


How to Run the Project

1. Open the project in Java IDE (Eclipse or any IDE)

2. Compile the program:

   javac Main.java

3. Run the application:

   java Main

4. Use the CLI menu to:

   * Add products
   * Manage carts
   * Place orders
   * View logs and events


Author

Srinivas Kottakota


Final Note

This project focuses on simulating real-world backend challenges such as concurrency, failure recovery, and system consistency in a simplified environment. It is designed to demonstrate strong understanding of system design principles rather than just basic CRUD operations.
