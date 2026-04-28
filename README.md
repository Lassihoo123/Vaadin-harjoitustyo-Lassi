# Yritys — Vaadin + Spring Boot harjoitustyö

Tekijä: Lassi Hirvasvuopio

## Käynnistys

```
mvn spring-boot:run
```

Avaa selaimessa: http://localhost:8080

## Kirjautumistiedot

| Käyttäjä | Salasana | Roolit |
|---|---|---|
| `admin` | `admin123` | ADMIN, SUPER, USER |
| `super` | `super123` | SUPER, USER |
| `user`  | `user123`  | USER |

Salasanat tallennetaan tietokantaan **BCrypt-hashattuna** (`AppUser.passwordHash`), ei selväkielisenä.

## H2-konsoli

http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:yritysdb`
- Käyttäjä: `sa`
- Salasana: (tyhjä)

---

# Työraportti



---

## Data, entiteetit ja CRUD

### Kohta 1 — Yksi entiteetti

**Entiteetti:** `Department` (osasto)
- Entiteetti: `entity/Department.java`
- Repository: `repository/DepartmentRepository.java`
- Service: `service/DepartmentService.java`
- Listaus + lomake + muokkaus + poisto: `views/DepartmentView.java`
  - Listaus = `Grid<Department>` (rivi 31)
  - Tallennus- ja muokkauslomake = sama `Dialog` + `FormLayout` (rivit 71–100)
  - Poisto = "Poista"-painike gridissä (rivi 50)

CRUD toimii käyttöliittymästä Spring Data JPA:n kautta H2-tietokantaan asti.

### Kohta 2 — 1:1-relaatio

**Relaatio:** `Employee` 1:1 `EmployeeProfile`
- `Employee.java` rivi 39: `@OneToOne(mappedBy = "employee", cascade = CascadeType.ALL, orphanRemoval = true)`
- `EmployeeProfile.java` rivit 27–29: `@OneToOne` + `@JoinColumn(name = "employee_id", unique = true)`

**Näkyy gridissä:** `EmployeeView.java` rivit 73–74 — sarake "Puhelin (1:1 profiilista)" hakee tiedon profiilientiteetistä.

### Kohta 3 — 1:N-relaatio

**Relaatio:** `Department` 1:N `Employee`
- `Department.java` rivit 24–25: `@OneToMany(mappedBy = "department")`
- `Employee.java` rivit 43–45: `@ManyToOne` + `@JoinColumn(name = "department_id")`

**Näkyy gridissä:** `DepartmentView.java` rivit 45–47 — sarake "Työntekijät (1:N)" listaa osaston kaikki työntekijät. Lisäksi `EmployeeView.java` rivit 71–72 näyttää työntekijän osaston.

### Kohta 4 — M:N-relaatio

**Relaatio:** `Employee` M:N `Project`
- `Employee.java` rivit 48–54: `@ManyToMany` + `@JoinTable(name = "employee_project", ...)`
- `Project.java` rivit 31–32: `@ManyToMany(mappedBy = "projects")`

**Näkyy gridissä:**
- `EmployeeView.java` rivit 75–77: sarake "Projektit (M:N)"
- `ProjectView.java` rivit 47–49: sarake "Työntekijät (M:N)"

### Kohta 5 — Validoitavia kenttiä (vähintään 5)

Tarkistettu yhteensä **yli 10 validoitua kenttää**:

| Entiteetti | Kenttä | Validointi | Rivi |
|---|---|---|---|
| Employee | firstName | `@NotBlank`, `@Size(min=2, max=50)` | 14–16 |
| Employee | lastName | `@NotBlank`, `@Size(min=2, max=50)` | 19–21 |
| Employee | email | `@Email`, `@NotBlank` | 24–26 |
| Employee | hireDate | `@NotNull`, `@PastOrPresent` | 29–31 |
| Employee | salary | `@Min(0)`, `@Max(1000000)` | 34–35 |
| Department | name | `@NotBlank`, `@Size(min=2, max=100)` | 14–16 |
| Department | description | `@Size(max=500)` | 19 |
| Project | name | `@NotBlank`, `@Size(min=2, max=100)` | 16–18 |
| Project | startDate | `@NotNull` | 25 |
| EmployeeProfile | birthDate | `@Past` | 19 |
| EmployeeProfile | address | `@Size(max=200)` | 13 |
| EmployeeProfile | bio | `@Size(max=1000)` | 22 |

Käyttöliittymässä validointi näkyy lisäksi `Binder`-luokan kautta:
`EmployeeView.java` rivit 123–132 (asRequired + EmailValidator).

---

## Suodattaminen (Criteria API)

Toteutettu `service/EmployeeService.java` metodissa `search(...)` (rivit 53–101).

Toteutus käyttää Spring Data JPA:n `Specification`-rajapintaa, joka on rakennettu **Criteria API:n päälle** — `root`, `query`, `cb` (`CriteriaBuilder`) ovat suoraan `jakarta.persistence.criteria`-pakkauksesta. Predikaatit lisätään dynaamisesti vain jos käyttäjä on syöttänyt arvon (rivit 63, 72, 78, 81, 86).

Hakukäyttöliittymä: `views/SearchView.java`.

### Kohta 1 — Suodatus useilla kentillä (vähintään 3)

`SearchView.java` rivit 58–70: viisi syötekenttää
- Hakusana (TextField, rivi 58)
- Osasto (ComboBox, rivi 61)
- Palkattu alkaen (DatePicker, rivi 65)
- Palkattu päättyen (DatePicker, rivi 66)
- Projekti (ComboBox, rivi 68)

### Kohta 2 — Päivämäärävälihaku

`EmployeeService.java` rivit 78–83:
```java
if (hireFrom != null) predicates.add(cb.greaterThanOrEqualTo(root.get("hireDate"), hireFrom));
if (hireTo != null)   predicates.add(cb.lessThanOrEqualTo(root.get("hireDate"), hireTo));
```

### Kohta 3 — Suodatus relaatioon JOIN:lla

`EmployeeService.java` rivit 72–75 (osasto-JOIN) ja rivit 86–92 (projekti-JOIN):
```java
Join<Employee, Department> deptJoin = root.join("department", JoinType.INNER);
predicates.add(cb.equal(deptJoin.get("id"), department.getId()));
```

### Kohta 4 — Suodatus relaation ominaisuuden perusteella

`EmployeeService.java` (osaston nimi -kentässä SearchView'ssä):
- `SearchView.java` "Osaston nimi sisältää" -tekstikenttä
- Criteria-koodissa: `cb.like(cb.lower(deptJoin.get("name")), "%" + osastonNimi + "%")`



### Kohta 5 — Monimutkainen (X OR Y) AND Z

`EmployeeService.java` rivit 63–69: OR-ryhmä yhdistettynä AND-ehtoihin:
```java
predicates.add(cb.or(firstNameLike, lastNameLike, emailLike));

return cb.and(predicates.toArray(new Predicate[0]));
```

Lopullinen rakenne: **(firstName LIKE x OR lastName LIKE x OR email LIKE x) AND department = ? AND hireDate BETWEEN ? AND ? AND project = ?**

---

## Tyylit ja ulkoasu

### Kohta 1 — Globaalit tyylit

`src/main/frontend/themes/yritys/styles.css` rivit 2–10:
- Oma väripaletti: `--lumo-primary-color: #2e7d32` (tumman vihreä)
- Oletusfontti vaihdettu: `--lumo-font-family: 'Inter', 'Helvetica Neue', Arial, sans-serif`
- Komponenttien kaarevuus: `--lumo-border-radius-m: 10px`, `--lumo-border-radius-l: 14px`
- Nappien syvyys: `--lumo-button-shadow: 0 2px 4px rgba(0, 0, 0, 0.1)`

### Kohta 2 — Komponentin tyylimuokkaukset (a, b, c)

**a) `addClassName`** — `views/HomeView.java` rivi 18:
```java
addClassName("home-view");
```
Käytetään myös: `EmployeeView` rivi 49, `DepartmentView` rivi 35, `ProjectView` rivi 36, `SearchView` rivi 43, `LoginView` rivi 18, `AdminView` rivi 17.

**b) `getStyle().set()`** — `views/HomeView.java` rivit 23–25:
```java
title.getStyle().set("color", "var(--lumo-primary-color)");
title.getStyle().set("border-bottom", "3px solid var(--lumo-primary-color)");
title.getStyle().set("padding-bottom", "0.5rem");
```

**c) `addThemeVariants`** — `views/EmployeeView.java` rivi 62:
```java
add.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SUCCESS);
```
Käytetään myös: `EmployeeView` rivi 165 ja 175 (Notification-variantit).

### Kohta 3 — Näkymäkohtainen CSS

`themes/yritys/styles.css` rivit 12–35: selektorit `.search-view vaadin-text-field`, `.search-view vaadin-date-picker`, `.search-view vaadin-combo-box`, `.search-view vaadin-button` muokkaavat **neljää eri Vaadin-komponenttityyppiä** vain hakunäkymässä (border-radius, taustaväri, painikkeen tyyli).

### Kohta 4 — Lumo Utility -luokat (vähintään 5)

`views/SearchView.java` rivit 50–56:
```java
searchPanel.addClassNames(
    LumoUtility.Background.CONTRAST_5,    // 1. Background
    LumoUtility.Padding.LARGE,            // 2. Padding
    LumoUtility.BorderRadius.LARGE,       // 3. BorderRadius
    LumoUtility.BoxShadow.SMALL,          // 4. BoxShadow
    LumoUtility.Margin.Bottom.MEDIUM      // 5. Margin
);
```
**5/5 vaadittua luokkaa.** Lisäksi `HomeView.java` rivit 33–41 käyttää 6 utility-luokkaa.

### Kohta 5 — Hover, focus ja transition

`themes/yritys/styles.css` rivit 23–35:
```css
.search-view vaadin-button {
    transition: transform 0.2s ease, box-shadow 0.2s ease;
}
.search-view vaadin-button:hover {
    transform: scale(1.03);
    box-shadow: 0 4px 12px rgba(46, 125, 50, 0.3);
}
.search-view vaadin-button:focus {
    outline: 2px solid var(--lumo-primary-color);
    outline-offset: 2px;
}
```

---

## Ulkoasu ja rakenne (SPA)

### Kohta 1 — SPA + MainLayout

`layout/MainLayout.java` rivi 19: `public class MainLayout extends AppLayout`.

Kaikki näkymät käyttävät `@Route(value = "...", layout = MainLayout.class)`:
- `HomeView` rivi 11
- `EmployeeView` rivi 31
- `DepartmentView` rivi 25
- `ProjectView` rivi 26
- `SearchView` rivi 30
- `AdminView` rivi 11

### Kohta 2 — Vähintään kolme erityyppistä näkymää

1. **`HomeView`** — esittelysivu: otsikko + paragraafi + ominaisuuslista (`UnorderedList`) korostepaneelissa. Tekstipainotteinen.
2. **`EmployeeView`** — taulukkopainotteinen: työkalupalkki + iso `Grid` + Dialog-pohjainen lomake muokkaukseen.
3. **`SearchView`** — lomakepainotteinen: `FormLayout`-paneeli yläosassa + tulosgrid alla.

Kaikki kolme käyttävät `MainLayout`ia ja toimivat navigaatiossa.

### Kohta 3 — Header

`MainLayout.java` rivit 29–53 (`createHeader()`):
- DrawerToggle (rivi 30)
- Sovelluksen nimi `H1("Yritys")` (rivi 32)
- Käyttäjän tunnistetieto `Span(currentUsername())` (rivi 35)
- Logout-painike (rivit 40–43), kutsuu `authContext.logout()`

### Kohta 4 — Navigaatio

`MainLayout.java` rivit 55–92 (`createDrawer()`):
- Linkit: Etusivu, Työntekijät, Osastot, Projektit, Edistynyt haku, Hallinta
- **Eri ikoni jokaiseen näkymään:** `VaadinIcon.HOME`, `USERS`, `OFFICE`, `CLIPBOARD`, `SEARCH`, `COG`
- **Aktiivisen sivun korostus:** `setHighlightCondition(...)` rivit 98–99

### Kohta 5 — Footer

`MainLayout.java` rivit 78–89:
- Tekijän nimi: "Tekijä: Lassi Hirvasvuopio"
- Copyright: "© 2026 Yritys-sovellus"
- Linkki: GitHub-anchor
- Erottuva ulkoasu: `Background.CONTRAST_5`, `Padding.MEDIUM`, `BorderRadius.MEDIUM`, `TextColor.SECONDARY`, `FontSize.SMALL`



---

## Autentikointi ja tietoturva

### Kohta 1 — Spring Security + käyttäjäentiteetti + roolit + hash

- **Spring Security käytössä:** `security/SecurityConfig.java` extends `VaadinWebSecurity`
- **Oma käyttäjäentiteetti:** `entity/AppUser.java` (username, passwordHash, roles)
- **Kolme roolia:** ADMIN, SUPER, USER — määritelty `security/DataInitializer.java` riveillä 40–60
- **Hashed-salasana:** ei selväkielistä, kenttä on `passwordHash` (`AppUser.java` rivi 16). Hashays tehdään `BCryptPasswordEncoder`illa (`SecurityConfig.java` rivit 30–32, käytetään `DataInitializer.java` riveillä 43, 51, 58).
- **UserDetailsService:** `security/AppUserDetailsService.java` lukee käyttäjät tietokannasta.

Kaksi vaadittua käyttäjää (admin/admin123 ja user/user123) plus super/super123 luodaan automaattisesti sovelluksen käynnistyessä.

### Kohta 2 — Roolikohtaiset näkyvyydet

| Sivu | Näkyvyys | Toteutus |
|---|---|---|
| `HomeView` | Kaikille (myös kirjautumattomille) | `@AnonymousAllowed` rivi 13 |
| `EmployeeView`, `DepartmentView`, `ProjectView`, `SearchView` | Kirjautuneille | `@PermitAll` |
| Super- ja user-käyttäjien sivu | SUPER + USER | *(toteutetaan `@RolesAllowed({"SUPER", "USER"})`-näkymänä)* |
| `AdminView` | Vain ADMIN | `@RolesAllowed("ADMIN")` rivi 13 |

---

## Muut toiminnallisuudet

### Kohta 1 — GitHub-julkaisu

Yhteensä 21 vaatimusta täytetty, tavoite arvosana 3

✅ Projekti julkaistu osoitteessa: https://github.com/Lassihoo123/Vaadin-harjoitustyo-Lassi

