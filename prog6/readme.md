# Keep Dishes Going (KDG) Project Status

## Challenges & Accomplishments

### Challenges

* **Event Sourcing for Price Criteria:** Implementing the event-sourced price criteria (US 32) was a significant challenge. It required a system that could not only store new price definitions but also allow the restaurant module to query historical price categories for any given date to build an accurate price evolution graph (US 26).

* **Backend Decoupling (DDD & Hexagonal):** Adhering strictly to Domain-Driven Design (DDD) concepts and a Hexagonal Architecture was a primary focus.

* **Data Projections & DTOs:** Did it for security reasons

* **API Naming & FE/BE Communication:**  Handling data structures, such as the weekly opening hours, required custom (de)serializers

### Accomplishments

* **Architectural Separation:** Clean architectural separation in the backend. The Hexagonal (Ports & Adapters) structure is clear, with a rich domain model at its core.

* **Implementation of Most User Stories:**

* ** (End-to-End Experience):** The customer can track things in real time.

---

## ✅ Finished Features

### Backend

* **US 1, 31:** Owner authentication (`SecurityConfig.java`) and enforcement of one restaurant per owner (`OpenRestaurantUseCaseImpl.java`).
* **US 2:** Restaurant creation flow with all required fields (`OpenRestaurantUseCase.java`, `RestaurantController.java`).
* **US 3:** Creating and updating dishes in a `DRAFT` state (`AddDishToDraftsUseCaseImpl.java`, `UpdateDraftDishUseCaseImpl.java`).
* **US 4, 5:** Publishing and unpublishing dishes, changing their state (`PublishDishUseCase.java`, `UnpublishDishUseCase.java`).
* **US 6:** Applying all pending (draft) dish changes at once (`ApplyAllPendingDishChangesUseCase.java`).
* **US 7:** Scheduling a batch of dish changes for a future time and processing them (`ScheduleDishChangesUseCase.java`, `ScheduledChangeProcessor.java`).
* **US 8:** Immediately marking dishes as `OUT_OF_STOCK` or back in stock (`MarkDishOutOfStockUseCase.java`, `RestockDishUseCase.java`).
* **US 9:** Storing opening hours and providing an endpoint to manually open/close the restaurant (`SetRestaurantOpenUseCase.java`).
* **US 10:** Endpoints for owners to accept or reject pending orders (`AcceptOrderUseCase.java`, `RejectOrderUseCase.java`).
* **US 11:** Automatic rejection of stale orders after 5 minutes (`AutoRejectStaleOrdersUseCaseImpl.java`, `AutoRejectPendingOrdersScheduler.java`).
* **US 12:** Endpoint to mark an accepted order as `READY` for pickup (`MarkOrderReadyUseCase.java`).
* **US 15:** Endpoint to fetch a single restaurant's public details (`FindRestaurantByIdQuery.java`).
* **US 16:** Restaurant search endpoint with filtering by cuisine, price range, distance, and guesstimated time (`FindRestaurantsQuery.java`).
* **US 17, 18:** Menu endpoint with filtering by dish type/food tags and sorting by price/name (`FindMenuQuery.java`).
* **US 19:** Guesstimated delivery time calculation based on distance, prep time, and busyness (`EstimateDeliveryTimeQuery.java`).
* **US 22:** Order placement endpoint that fixes items and prices at checkout (`PlaceOrderUseCase.java`).
* **US 25:** Order tracking endpoint to get the current status of an order (`FindOrderStatusQuery.java`).
* **US 26:** Event-sourced query to show a restaurant's price category evolution over time (`GetPriceEvolutionQuery.java`).
* **US 27:** Business logic enforcing the 10-published-dish limit (`Restaurant.java`, `TooManyPublishedDishesException.java`).
* **US 28, 29:** Full RabbitMQ integration to publish `OrderAcceptedEvent` / `OrderReadyForPickupEvent` and consume `pickedup` / `delivered` / `location` events (`DeliveryEventListener.java`, `Order.java`).
* **US 30:** Public access configured for all customer-facing endpoints (`SecurityConfig.java`).
* **US 32:** Admin-only endpoints to update platform-wide price range criteria (`PlatformAdminController.java`, `UpdatePriceCriteriaUseCase.java`).

### Frontend

* **US 1, 31:** Secure owner-only routes (`OwnerRoute.tsx`) and redirect to restaurant creation if none exists (`OwnerDashboard.tsx`).
* **US 2:** A complete "Create Restaurant" form (`CreateRestaurant.tsx`) that collects all required data, including opening hours.
* **US 3, 4, 5:** A "Manage Menu" page (`OwnerMenu.tsx`) allowing owners to create drafts, edit drafts, publish, and unpublish dishes.
* **US 6:** "Apply All Drafts" button to publish all pending changes (`OwnerMenu.tsx`).
* **US 7:** UI for staging multiple dish changes and scheduling them to be applied at a future date/time (`OwnerMenu.tsx`).
* **US 8:** "Mark Out of Stock" / "Mark Back in Stock" buttons for immediate status changes (`OwnerMenu.tsx`).
* **US 9:** "Open" / "Close" toggle buttons on the owner dashboard (`OwnerRestaurantHeader.tsx`).
* **US 10, 12:** An `OrdersTable.tsx` component on the `OwnerDashboard.tsx` to accept, reject (with reason), and mark orders as ready.
* **US 13:** A `HomePage.tsx` that directs customers to the restaurant list.
* **US 14:** Restaurant exploration via a filterable list of cards (`RestaurantsList.tsx`).
* **US 15:** A detailed restaurant view page (`RestaurantDetail.tsx`).
* **US 16:** Filtering on the `RestaurantsList.tsx` page by cuisine, price range, distance, and delivery time.
* **US 17, 18:** Filtering and sorting of dishes on the `RestaurantDetail.tsx` page (`MenuFilters.tsx`).
* **US 19:** Guesstimated delivery time is displayed on both the restaurant list and detail pages.
* **US 20:** A global basket (`BasketContext.tsx`) that holds items from a single restaurant.
* **US 21:** Pre-checkout validation to ensure the restaurant is still open and basket items are in stock (`Checkout.tsx`).
* **US 22, 23:** A full checkout form (`Checkout.tsx`) for customer details and delivery, with a mocked payment step.
* **US 24, 25:** Automatic redirection to a `TrackOrder.tsx` page after checkout, which polls for real-time status updates.
* **US 26:** A `PriceEvolutionChart.tsx` component that visualizes the price category history on the restaurant detail page.
* **US 30:** All customer-facing pages and API calls are public and do not require login.
* **US 32:** An `AdminDashboard.tsx` page allowing an admin to update the price range definitions.

---

## ❌ Unfinished / Planned Features

* **US 14 (Partial):** As a customer, I want to explore restaurants in a list or on a map.
    * **Status:** Partially Implemented.
    * **Notes:** The list view (`RestaurantsList.tsx`) is complete. The **map view was not implemented**.

* **US 29 (Partial):** RabbitMQ courier live coordinates aren't stored in the database.
    * **Status:** Not Implemented.
    * **Notes:** The backend consumes the `delivery.*.order.location.v1` message and updates the `Order` aggregate, but the coordinates are not persisted to the database.