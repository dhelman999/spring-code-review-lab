# Challenge overlays

Each folder contains the files introduced or modified by that PR challenge.
Run `scripts/setup-branches.ps1` from the repo root to create git branches automatically.

| Challenge | Branch | Files |
|-----------|--------|-------|
| PR 01 | `pr/01-order-search-by-reference` | OrderRepository, OrderService, OrderController |
| PR 02 | `pr/02-subscription-renewal` | SubscriptionService, SubscriptionController |
| PR 03 | `pr/03-order-export-csv` | OrderExportService, OrderExportController, OrderExportRow |
| PR 04 | `pr/04-payment-retry` | PaymentRetryService, PaymentRetryController, PaymentGateway |
| PR 05 | `pr/05-pricing-refactor` | PricingService (refactored), PricingServiceTest |
