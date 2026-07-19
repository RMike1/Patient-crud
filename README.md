# Patient CRUD Training

A **small hospital-style patient CRUD** using the same technology family as OpenClinic GA:

| Stack | This project | OpenClinic GA |
|-------|--------------|---------------|
| Java | 8 | 8 |
| Tomcat | 8.5 | 8.5 |
| MySQL | 5.7 | 5.7 |
| View | JSP | JSP |
| Controller | Servlet + `web.xml` | Struts `ActionServlet` + `*.do` |
| Database access | JDBC | JDBC (`AdminPerson`, `MedwanQuery`) |
| Run with | Docker Compose | Docker Compose |

This project uses **clean MVC**. OpenClinic is older and often mixes View + Controller inside JSPs — use this app to learn the pattern, then compare with OpenClinic.

---

## Start (one command)

```bash
cd /Users/apple/Projects/Courses/patient-crud
docker compose up --build -d
```

Open:

```text
http://localhost:10089/
```

You should see a patient list with **Jean Mukiza** and **Alice Uwase**.

Stop / wipe DB:

```bash
docker compose down        # stop
docker compose down -v     # stop + delete MySQL data (fresh seed next start)
```

Ports (so it can run next to OpenClinic):

| Service | Host port |
|---------|-----------|
| Tomcat | **10089** |
| MySQL | **13307** |

---

## MVC in one sentence

```text
Model      = Patient + PatientDAO + MySQL   (data)
View       = JSP pages                     (what you see)
Controller = PatientServlet + web.xml      (receives request, chooses next step)
```

### Files

```text
web.xml                 → URL /patients goes to PatientServlet
PatientServlet.java     → Controller (list / new / edit / create / update / delete)
Patient.java            → Model fields
PatientDAO.java         → Model + JDBC (SQL)
Db.java                 → opens MySQL connection
patient-list.jsp        → View: table
patient-form.jsp        → View: create/edit form
01-patients.sql         → creates table + sample rows
```

---

## Request lifecycle (hospital analogy)

```text
Browser asks for /patients
        ↓
web.xml (directory board) → PatientServlet
        ↓
PatientServlet (receptionist)
   - asks PatientDAO for data
   - puts results on the request
   - forwards to a JSP
        ↓
PatientDAO (records clerk) uses JDBC
   Connection / PreparedStatement / ResultSet
        ↓
MySQL (filing room)
        ↓
JSP (display board) shows HTML
        ↓
Browser shows the page
```

```mermaid
flowchart LR
  Browser -->|GET /patients| WebXml
  WebXml --> Servlet
  Servlet -->|findAll| DAO
  DAO -->|JDBC SQL| MySQL
  MySQL --> DAO
  DAO --> Servlet
  Servlet -->|forward| JSP
  JSP --> Browser
```

---

## CRUD map

| Action | Browser | Servlet | SQL |
|--------|---------|---------|-----|
| **C**reate | New patient form → Save | `action=create` POST | `INSERT` |
| **R**ead | Open list / Edit | `action=list` / `edit` GET | `SELECT` |
| **U**pdate | Edit form → Save | `action=update` POST | `UPDATE` |
| **D**elete | Delete button | `action=delete` POST | `DELETE` |

Try it:

1. Click **+ New patient** → create someone.
2. Click **Edit** → change the phone.
3. Click **Delete** → remove a row.
4. Refresh the list → data came from MySQL.

Check DB yourself:

```bash
docker exec -it patient-crud-db mysql -utraining -ptraining training_hospital \
  -e "SELECT id, last_name, first_name, phone FROM patients;"
```

---

## Compare with OpenClinic patient search

| Step | This training app | OpenClinic GA |
|------|-------------------|---------------|
| Form / list URL | `/patients` | `/patientslist.do` |
| Router | `web.xml` → `PatientServlet` | `web.xml` → Struts `ActionServlet` (`*.do`) |
| Route config | servlet-mapping in `web.xml` | `struts-config.xml` path `/patientslist` |
| Controller | `PatientServlet` only | Light Struts action + **lots of logic in JSP** |
| List page | `WEB-INF/views/patient-list.jsp` (view only) | `_common/patientslist.jsp` (view **and** calls Java) |
| Model / SQL | `PatientDAO.findAll()` | `AdminPerson.getAllPatients(...)` |
| Connection | `Db.getConnection()` | `MedwanQuery.getInstance().getAdminConnection()` |
| JDBC | `PreparedStatement` + `ResultSet` | same idea in `AdminPerson.java` |

### Important teaching point

**Clean MVC (this project):**

```text
Browser → Servlet → DAO → MySQL → Servlet → JSP → Browser
```

**Legacy OpenClinic:**

```text
Browser → Struts (.do) → patientslist.jsp → AdminPerson → MySQL → same JSP draws HTML
```

So in OpenClinic, `patientslist.jsp` often acts as **View + part of Controller**.  
In this training app, the JSP only displays data the servlet prepared.

---

## Classroom exercises

1. Change a column header in `patient-list.jsp` → rebuild or refresh after redeploy.
2. Add a field (e.g. `email`) — table SQL + `Patient` + DAO + form + list.
3. Trace one click: which method runs in `PatientServlet`? which SQL in `PatientDAO`?
4. Open OpenClinic `AdminPerson.getAllPatients` and find `Connection`, `prepareStatement`, `executeQuery` — same JDBC pattern.

---

## Rebuild after code changes

```bash
docker compose up --build -d
```

Or, for local Maven (optional, if JDK 8 + Maven installed):

```bash
mvn -DskipTests package
```

---

## Reset everything

```bash
docker compose down -v
docker compose up --build -d
```
