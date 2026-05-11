# Store Project Guide

Tai lieu nay giup ban nam tong quat du an `store` theo dung luong chay thuc te cua codebase.

## Stack chinh

- Spring Boot 2.7.12
- Spring Web
- Spring Data JPA + MySQL
- Spring Security + JWT
- Thymeleaf chi dung de resolve HTML view
- Frontend render bang HTML + JavaScript thu cong
- Cloudinary de upload anh
- Java Mail de gui email
- MoMo de thanh toan

## Cach chay va nhung gi can biet truoc

- Entry point: `src/main/java/com/web/StoreApplication.java`
- Cau hinh app: `src/main/resources/application.properties`
- Database mac dinh: `jdbc:mysql://localhost:3306/store`
- Hibernate: `spring.jpa.hibernate.ddl-auto=update`
- View resolver:
  - prefix: `/views/`
  - suffix: `.html`

## Ket luan quan trong ve giao dien

Du an co dependency Thymeleaf, nhung phan lon du lieu khong duoc bind bang `th:*`.
Thuc te hien tai la:

1. Spring MVC tra ve file HTML trong `src/main/webapp/views`
2. HTML import cac file JavaScript
3. JavaScript goi REST API `/api/**`
4. JSON tra ve duoc chen vao DOM

No la mo hinh "server tra HTML shell + client-side JS render du lieu", khong phai Thymeleaf SSR day du.

## Thu tu doc du an de hieu nhanh

1. `pom.xml`
2. `src/main/resources/application.properties`
3. `src/main/java/com/web/config/*`
4. `src/main/java/com/web/entity/*`
5. `src/main/java/com/web/repository/*`
6. `src/main/java/com/web/jwt/*`
7. `src/main/java/com/web/api/*`
8. `src/main/java/com/web/controller/*`
9. `src/main/webapp/views/*`
10. `src/main/webapp/js/*` va `src/main/webapp/admin/js/*`

## Tai lieu chi tiet

Xem tai lieu chi tiet tai `docs/architecture-guide.md`.

Tai lieu nay gom:

- Kien truc tong the
- Giai thich tung nhom file
- So do quan he entity
- Luong dang nhap JWT
- Luong san pham, gio hang, dat hang
- Luong admin
- Ban do file de tra cuu nhanh
