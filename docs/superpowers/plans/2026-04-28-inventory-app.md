# Inventory Reconciliation App Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build a Java-based Android app for inventory reconciliation using Supabase for Auth and Data.

**Architecture:** Package-by-layer (ui, model, network, adapter). Retrofit for networking with two specialized clients (Auth and Rest). EncryptedSharedPreferences for secure JWT storage.

**Tech Stack:** Java, Android SDK (API 29+), Retrofit 2.9.0, OkHttp 4.11.0, Gson 2.10.1, Material Components, Security-Crypto.

---

### Task 1: Project Setup & Dependencies

**Files:**
- Modify: `app/build.gradle.kts`
- Modify: `gradle/libs.versions.toml`
- Modify: `local.properties`

- [ ] **Step 1: Add versions to libs.versions.toml**
```toml
retrofit = "2.9.0"
okhttp = "4.11.0"
gson = "2.10.1"
securityCrypto = "1.1.0-alpha06"
```

- [ ] **Step 2: Add libraries to libs.versions.toml**
```toml
retrofit = { group = "com.squareup.retrofit2", name = "retrofit", version.ref = "retrofit" }
converter-gson = { group = "com.squareup.retrofit2", name = "converter-gson", version.ref = "retrofit" }
okhttp = { group = "com.squareup.okhttp3", name = "okhttp", version.ref = "okhttp" }
logging-interceptor = { group = "com.squareup.okhttp3", name = "logging-interceptor", version.ref = "okhttp" }
security-crypto = { group = "androidx.security", name = "security-crypto", version.ref = "securityCrypto" }
```

- [ ] **Step 3: Update app/build.gradle.kts dependencies and BuildConfig**
```kotlin
android {
    buildFeatures {
        buildConfig = true
    }
}
dependencies {
    implementation(libs.retrofit)
    implementation(libs.converter.gson)
    implementation(libs.okhttp)
    implementation(libs.logging.interceptor)
    implementation(libs.security.crypto)
    // ... existing deps
}
```

- [ ] **Step 4: Add Supabase placeholders to local.properties**
```properties
SUPABASE_URL=https://your-project.supabase.co
SUPABASE_KEY=your-anon-key
```

- [ ] **Step 5: Sync project**
Run: `./gradlew help` (to trigger sync)

---

### Task 2: Data Models

**Files:**
- Create: `app/src/main/java/com/codram/inventariocarmen/model/AuthResponse.java`
- Create: `app/src/main/java/com/codram/inventariocarmen/model/InventarioConProducto.java`

- [ ] **Step 1: Create AuthResponse.java**
```java
package com.codram.inventariocarmen.model;
public class AuthResponse {
    public String access_token;
}
```

- [ ] **Step 2: Create InventarioConProducto.java with inner Product class**
```java
package com.codram.inventariocarmen.model;
public class InventarioConProducto {
    public long id;
    public long id_producto;
    public int Anterior;
    public Integer Actual;
    public Product Productos;

    public static class Product {
        public String Nombre;
        public float Precio;
        public String Formato;
        public String Marca;
    }

    public String getNombreCompleto() {
        return Productos != null ? Productos.Nombre + " " + Productos.Formato : "";
    }
}
```

---

### Task 3: Network Layer - SupabaseClient

**Files:**
- Create: `app/src/main/java/com/codram/inventariocarmen/network/SupabaseClient.java`

- [ ] **Step 1: Implement SupabaseClient with Interceptors**
```java
package com.codram.inventariocarmen.network;
// Imports: Retrofit, OkHttpClient, SharedPreferences, etc.
public class SupabaseClient {
    private static final String PREF_NAME = "secure_prefs";
    private static final String KEY_JWT = "jwt_token";
    // ... singleton and Retrofit instances for Auth and Rest
    // Include EncryptedSharedPreferences logic
}
```

---

### Task 4: Network Layer - Services

**Files:**
- Create: `app/src/main/java/com/codram/inventariocarmen/network/AuthService.java`
- Create: `app/src/main/java/com/codram/inventariocarmen/network/InventarioService.java`

- [ ] **Step 1: Create AuthService.java**
```java
package com.codram.inventariocarmen.network;
import com.codram.inventariocarmen.model.AuthResponse;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;
import java.util.Map;

public interface AuthService {
    @POST("token?grant_type=password")
    Call<AuthResponse> login(@Body Map<String, String> credentials);
}
```

- [ ] **Step 2: Create InventarioService.java**
```java
package com.codram.inventariocarmen.network;
import com.codram.inventariocarmen.model.InventarioConProducto;
import retrofit2.Call;
import retrofit2.http.*;
import java.util.List;
import java.util.Map;

public interface InventarioService {
    @GET("Inventario?select=*,Productos(*)")
    Call<List<InventarioConProducto>> getInventario();

    @PATCH("Inventario")
    Call<Void> updateActual(@Query("id") String idFilter, @Body Map<String, Object> body);
}
```

---

### Task 5: UI - LoginActivity

**Files:**
- Create: `app/src/main/res/layout/activity_login.xml`
- Create: `app/src/main/java/com/codram/inventariocarmen/ui/LoginActivity.java`

- [ ] **Step 1: Design activity_login.xml**
Include TextInputLayouts for Email/Password and a Button.

- [ ] **Step 2: Implement LoginActivity.java**
Logic for validation, calling AuthService, saving token, and navigating to MainActivity.

---

### Task 6: UI - MainActivity & Adapter

**Files:**
- Create: `app/src/main/res/layout/activity_main.xml`
- Create: `app/src/main/res/layout/item_inventario.xml`
- Create: `app/src/main/java/com/codram/inventariocarmen/ui/MainActivity.java`
- Create: `app/src/main/java/com/codram/inventariocarmen/adapter/InventarioAdapter.java`

- [ ] **Step 1: Design item_inventario.xml**
Row with columns for Product, Price, Prev, Actual (EditText), and Save Button.

- [ ] **Step 2: Implement InventarioAdapter.java**
Bind data and handle the Save button click callback.

- [ ] **Step 3: Implement MainActivity.java**
Setup RecyclerView, fetch data using InventarioService, and handle the update callback.

---

### Task 7: Final Integration

**Files:**
- Modify: `app/src/main/AndroidManifest.xml`

- [ ] **Step 1: Add Permissions and Set Launcher**
Add INTERNET permission and configure LoginActivity as MAIN/LAUNCHER.
