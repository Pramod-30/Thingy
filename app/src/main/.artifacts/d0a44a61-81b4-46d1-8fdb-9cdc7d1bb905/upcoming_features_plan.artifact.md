# Upcoming Features Implementation Plan

## Overview
This plan outlines the design and implementation steps for the next major feature iteration of Thingy, addressing onboarding UX, live location integration, and intelligent distance-based fee mechanics.

---

## Feature 1: Live Location as an Alternate Address Option
### Objective
Allow customers to fetch their current GPS coordinates and reverse-geocode them into a readable delivery address as an alternate option to manual text entry.

### Proposed Changes
#### 1. UI & Location Permission Handling (`AuthScreens.kt` & Checkout screen)
- Add a "Use Current Live Location" button alongside the address input field.
- Request runtime location permissions (`ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION`).
- Use `FusedLocationProviderClient` to retrieve the latest GPS coordinates.
- Reverse geocode coordinates using Android's `Geocoder` or mock fallback for emulator testing.

---

## Feature 2: Streamlined Customer Sign-Up (Remove Default Address)
### Objective
Eliminate mandatory default address collection during customer sign-up to ensure a professional, frictionless onboarding experience.

### Proposed Changes
#### 1. Data Model & Repository (`models.kt`, `ThingyRepository.kt`)
- Make customer `address` optional during `registerCustomer` (defaulting to empty string `""`).
- Update `registerCustomer` validation in `ThingyViewModel.kt` to omit address checking.
#### 2. Auth UI (`AuthScreens.kt`)
- Remove the address input field from the Customer registration form.
- Direct new users straight into the app upon registration; prompt for delivery address dynamically at checkout or via profile settings.

---

## Feature 3: Internal Distance-Based Fee & Payout Engine
### Objective
Abstract complex fee methods (Flat ₹50 vs 15% order value) away from the customer view so they are decided internally to maximize rider profitability. Integrate distance-based pricing modifiers from shopkeeper to customer.

### Proposed Changes
#### 1. Fee Model Update (`models.kt`, `PlatformFeeConfig`)
- Encapsulate fee calculation logic internally within `PlatformFeeConfig` and `ThingyRepository`.
- Introduce distance calculation factor (`distanceKm`) between shop and customer.
- Compute dynamic delivery fee = Base Fee (Flat or %) + Distance Surcharge (e.g., ₹10 per km beyond 2km).
#### 2. Customer UI (`CustomerScreens.kt`)
- Display a clean, unified "Delivery & Platform Fee" item at checkout without exposing internal payment method splits (Flat vs 15% algorithms).
#### 3. Rider Payout Optimization (`ThingyRepository.kt`)
- Ensure rider payout dynamically scales with distance and platform earnings, guaranteeing fair compensation without transparency leakage to the end consumer.
