# DevConnect · Spring Boot Lab 01

**Disha Patel** · 25BCS10449 · Group A · Class of 2029

[disha.25bcs10449@sst.scaler.com](mailto:disha.25bcs10449@sst.scaler.com)

DevConnect manages developer profiles and the projects they own. Both APIs support skill search, full replacement and partial updates. The Group A starter's controllers delegate to transactional services, which map request and response DTOs and persist entities through Spring Data JPA.

## Run locally

Use Java 17, PostgreSQL and the included Maven wrapper. Start PostgreSQL and run these commands with a database administrator account if you need a new role and database. The first command prompts for a password.

```sh
createuser --pwprompt devconnect_a
createdb --owner=devconnect_a devconnecta
```

Set the connection details in the shell that will run Spring. This example uses Bash or Zsh and keeps the password out of shell history.

```sh
export DB_USERNAME=devconnect_a
export DB_URL=jdbc:postgresql://localhost:5432/devconnecta
printf 'Database password: '
read -rs DB_PASSWORD
echo
export DB_PASSWORD
./mvnw spring-boot:run
```

Check [the health endpoint](http://localhost:8080/health). Hibernate creates or updates the tables on startup and retains existing rows. Keep credentials out of source control.

### Add skills

Skills are reference data. After the first startup, connect to the same database with `psql -h localhost -U devconnect_a -d devconnecta` and run the following SQL.

```sql
INSERT INTO skills (name, category)
SELECT seed.name, seed.category
FROM (VALUES ('Java', 'Language'), ('Spring', 'Framework')) AS seed(name, category)
WHERE NOT EXISTS (SELECT 1 FROM skills s WHERE lower(s.name) = lower(seed.name));

SELECT skill_id, name FROM skills ORDER BY skill_id;
```

## API routes

All paths are relative to `http://localhost:8080/api/v1`. Send JSON bodies for POST, PUT and PATCH. GET uses only path and query parameters.

| Operation | Method | Developer route | Project route | Success |
| --- | --- | --- | --- | --- |
| Create | POST | `/developers` | `/projects` | 201 |
| List | GET | `/developers` | `/projects` | 200 |
| Retrieve | GET | `/developers/{id}` | `/projects/{id}` | 200 |
| Replace | PUT | `/developers/{id}` | `/projects/{id}` | 200 |
| Edit fields | PATCH | `/developers/{id}` | `/projects/{id}` | 200 |
| Search by skill | GET | `/developers/search?skill=java` | `/projects/search?skill=java` | 200 |
| List projects by owner | GET | — | `/projects/developers/{id}` | 200 |

Search matches a complete skill name, ignoring case. Each result appears once. A known developer with no owned projects and a search with no matches both return `200` with `[]`. Ownership follows `Project.owner`. A membership alone does not imply ownership.

## Request and response fields

| Resource | Required for POST and PUT | Optional fields | Server-managed fields |
| --- | --- | --- | --- |
| Developer | `name`, `email`, `phoneNumber`, `bio`, `yearsOfExperience` | `githubUrl`, `linkedInUrl`, `skillIds` | `id`, `createdAt`, `updatedAt`, `activeProjectCount` |
| Project | `projectTitle`, `description`, `ownerId` | `githubUrl`, `techStackSkillIds` | `projectId`, `createdAt` |

**PUT** replaces all writable fields. Omitting an optional URL clears it. Omitting a skill list or sending it as `null` clears that list.

**PATCH** changes only fields with non-null values. Omitted fields and explicit `null` values stay unchanged. Send `[]` to remove all skills. Use PUT to clear a URL. Both update methods preserve the ID and creation timestamp.

### Example workflow

Create a developer with `POST /developers`. Substitute the skill IDs returned by the SQL query.

```json
{
  "name": "Example Developer",
  "email": "developer@example.com",
  "phoneNumber": "+919800000001",
  "bio": "Writes compilers",
  "yearsOfExperience": 4.5,
  "skillIds": [1, 2]
}
```

Use the returned developer `id` as `ownerId` in `POST /projects`.

```json
{
  "projectTitle": "Compiler Notes",
  "description": "A collection of compiler examples",
  "ownerId": 1,
  "techStackSkillIds": [1]
}
```

A request to `PATCH /projects/{id}` with `{"projectTitle":"Compiler Notes v2","description":null}` changes only the title. The description, owner and tech stack remain unchanged.

Developer responses include `skills` and the number of owned projects in `activeProjectCount`. Project responses include `techStack` and an `owner` summary with only `id` and `name`. Skills in both responses are sorted by ID. Each skill summary contains `id`, `name` and `category`. Lists use the same response DTOs as individual lookups. Memberships and nested project collections are excluded.

| Status | When it applies |
| --- | --- |
| 400 | Missing required input, invalid developer details or a null element in a skill ID list |
| 404 | Unknown developer, project, owner or skill ID |
| 409 | Another developer already uses the email or phone number |

Project titles can repeat. Developers may keep their own email and phone number when updating a profile.

## Verification

Run `./mvnw test` with the database environment variables set. The MockMvc integration tests exercise both APIs through Spring MVC, the services and JPA. They flush changes and clear the persistence context before reading records back. Each test rolls back its data.

For manual verification, import the [Postman collection](postman/DevConnect-GroupA.postman_collection.json). Set `javaSkillId` and `springSkillId` to the database IDs and run the Developers folder before Projects. The create requests save the returned IDs. Use a fresh database or change the sample email and phone number before repeating the collection.

To check persistence, record the developer and project IDs after PATCH, stop the application and restart it against the same database. Repeat both GET requests and the projects-by-owner lookup. Compare the saved fields, creation timestamps, skills and owner with the responses before restart.
