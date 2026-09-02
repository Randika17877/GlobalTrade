# GlobalTrade SCM Enterprise Deployment & Operational Guide

## System Overview
**GlobalTrade SCM** is an Enterprise Java Beans (EJB 4.0) Jakarta EE 10 application deployed as a multi-module Enterprise Archive (`.ear`) on **GlassFish 7.0.21** or **Payara Server 6**.

---

## 1. Prerequisites & Prerequisites Setup

### Software Requirements:
- **Java Development Kit (JDK)**: OpenJDK / Eclipse Temurin 17 or higher
- **Build Tool**: Apache Maven 3.8+
- **Application Server**: Eclipse GlassFish 7.0.21 / Payara Server 6
- **Database**: MySQL Server 8.0+

---

## 2. Database & Data Source Configuration

### Step 2.1 — Create MySQL Database
Run the following SQL statement in your MySQL client:
```sql
CREATE DATABASE IF NOT EXISTS globaltrade_scm
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
```

### Step 2.2 — Configure GlassFish JDBC Resource
In GlassFish Admin Console (`http://localhost:4848`) or via CLI:
1. Create JDBC Connection Pool `GlobalTradePool`:
   - Driver Class: `com.mysql.cj.jdbc.Driver`
   - DatabaseName: `globaltrade_scm`
   - User / Password: `root` / `password` (or target DB credentials)
2. Create JDBC Resource:
   - JNDI Name: `jdbc/global_trade`
   - Pool Name: `GlobalTradePool`

---

## 3. JAAS Realm Setup (ScmRealm)

In GlassFish Admin Console (`Configurations -> server-config -> Security -> Realms`):
1. Click **New Realm**.
2. Name: `ScmRealm`
3. Class Name: `com.sun.enterprise.security.auth.realm.file.FileRealm` (or custom login module class `com.globaltrade.scm.web.security.ScmLoginModule`).
4. Set default JAAS Login Module to `ScmLoginModule`.

---

## 4. Build & EAR Assembly

To build the multi-module Enterprise Archive (`.ear`):

```powershell
cd c:\Users\User\Downloads\globaltrade-scm\globaltrade-scm
mvn clean install
```

The generated EAR artifact will be created at:
`globaltrade-scm-ear\target\globaltrade-scm-ear.ear`

---

## 5. Application Deployment

### Option A: Deployment via GlassFish CLI (`asadmin`)
```powershell
asadmin deploy --force=true globaltrade-scm-ear\target\globaltrade-scm-ear.ear
```

### Option B: Deployment via GlassFish Admin Console
1. Access `http://localhost:4848/`
2. Navigate to **Applications** -> **Deploy**.
3. Select `globaltrade-scm-ear.ear` and click **OK**.

---

## 6. Verification & Smoke Testing Endpoints

| Resource | Endpoint URL | Expected Result |
| :--- | :--- | :--- |
| **Logistics Portal UI** | `http://localhost:8080/globaltrade-scm-web/` | Web Dashboard Login Page |
| **System Metrics API** | `http://localhost:8080/globaltrade-scm-web/api/metrics` | JSON System Health Metrics |
| **Alerts API** | `http://localhost:8080/globaltrade-scm-web/api/alerts` | JSON Supply Chain Alerts |
| **Shipments API** | `http://localhost:8080/globaltrade-scm-web/api/shipments` | JSON Shipment Feed |

---

## 7. Default System User Seed Credentials

Upon startup, `ApplicationStartupBean` automatically initializes the following seed users:

| Username | Password | Role |
| :--- | :--- | :--- |
| `admin1` | `password123` | `SYSTEM_ADMIN` |
| `coordinator` | `password123` | `LOGISTICS_COORDINATOR` |
| `customs_officer` | `password123` | `CUSTOMS_AGENT` |
| `Acme_Freight` | `password123` | `VENDOR_REPRESENTATIVE` |
| `warehouse_mgr` | `password123` | `WAREHOUSE_MANAGER` |
