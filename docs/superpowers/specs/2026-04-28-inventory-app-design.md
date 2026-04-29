# Design Specification: Inventory Reconciliation App

**Date:** 2026-04-28
**Project:** InventarioCarmen
**Package:** `com.codram.inventariocarmen`
**Stack:** Java, Retrofit, Supabase, Material Design

## 1. Overview
A mobile application for sales representatives to perform inventory reconciliation. It authenticates users via Supabase Auth and manages inventory data via Supabase PostgREST API.

## 2. Architecture
The app follows a modular package-by-layer architecture:
- `com.codram.inventariocarmen.ui`: Activities (Login, Main)
- `com.codram.inventariocarmen.model`: Data transfer objects (DTOs)
- `com.codram.inventariocarmen.network`: Retrofit interfaces and client configuration
- `com.codram.inventariocarmen.adapter`: RecyclerView adapters

## 3. Data Models
### AuthResponse
- `access_token`: String (JWT)

### InventarioConProducto
- `id`: long
- `id_producto`: long
- `Anterior`: int
- `Actual`: Integer (nullable)
- `Productos`: Nested object containing:
    - `Nombre`: String
    - `Precio`: float
    - `Formato`: String
    - `Marca`: String

**Helper Methods:**
- `getNombreCompleto()`: Returns `Nombre + " " + Formato`.

## 4. Network Layer
### SupabaseClient
- Stores `SUPABASE_URL` and `SUPABASE_KEY` (from `BuildConfig`).
- Manages `EncryptedSharedPreferences` for JWT persistence.
- Provides two Retrofit instances:
    - **Auth**: Base URL `${URL}/auth/v1/`
    - **Rest**: Base URL `${URL}/rest/v1/`
- **Interceptors**:
    - Adds `apikey` header.
    - Adds `Authorization: Bearer <token>` header for Rest calls.
    - Adds `Content-Type: application/json`.
    - Adds `Prefer: return=representation`.

### Services
- **AuthService**: `POST /token?grant_type=password`
- **InventarioService**:
    - `GET /Inventario?select=*,Productos(*)`
    - `PATCH /Inventario?id=eq.{id}` (Payload: `{"Actual": value}`)

## 5. UI Components
### LoginActivity
- Inputs: Email (TextInput), Password (TextInput)
- Logic: Validates email format, shows ProgressBar, handles 400/401/422 errors.
- Persistence: Saves JWT on success.

### MainActivity
- Layout: Header (labels) + RecyclerView (items) + FABs (UI only).
- Logic: Fetches inventory on start. Implements `saveItem` callback for row updates.

### InventarioAdapter
- Rows: Name (TextView), Price (TextView), Previous (TextView), Actual (EditText), Save (Button).

## 6. Security
- API Keys: Stored in `local.properties` (not committed).
- Token Storage: AES256_GCM encrypted SharedPreferences.
- HTTPS: Mandatory for all Supabase communication.
