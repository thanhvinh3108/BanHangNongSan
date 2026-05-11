# Architecture Guide For `store`

## 1. Tong quan kien truc

Du an duoc to chuc quanh 8 lop chinh:

1. `application.properties`: cau hinh datasource, JPA, Thymeleaf
2. `config/*`: bat JPA, Web MVC, CORS, multipart, security, mail, Cloudinary, MoMo environment
3. `entity/*`: anh xa bang MySQL thanh object Java
4. `repository/*`: truy van DB bang JPA repository va `@Query`
5. `jwt/*` + `utils/UserUtils`: xac thuc JWT va lay user hien tai
6. `api/*`: nghiep vu chinh, tra JSON cho frontend
7. `controller/*`: map URL GET sang ten HTML view
8. `webapp/views` + `webapp/js`: HTML khung trang va JavaScript render du lieu

Luon nghi theo luong nay:

`MySQL -> Entity -> Repository -> API -> JSON -> HTML/JS -> DOM`

## 2. Cau hinh khoi dong va ket noi database

### `pom.xml`

File nay khai bao toan bo stack:

- `spring-boot-starter-web`: REST API va MVC
- `spring-boot-starter-data-jpa`: ORM va repository
- `mysql-connector-java`: ket noi MySQL
- `spring-boot-starter-thymeleaf`: resolve HTML view
- `spring-security-*` + `jjwt`: dang nhap JWT
- `spring-boot-starter-mail`: gui email kich hoat va quen mat khau
- `cloudinary-http44`: upload anh
- `okhttp`, `gson`, `google-http-client-jackson2`: dung cho MoMo va Google OAuth
- `springdoc-openapi-ui`: swagger UI

### `src/main/resources/application.properties`

Day la file cau hinh trung tam:

- `spring.datasource.url=jdbc:mysql://localhost:3306/store`
- `spring.datasource.username=root`
- `spring.datasource.password=`
- `spring.jpa.hibernate.ddl-auto=update`
- `spring.jpa.show-sql=true`
- `spring.thymeleaf.prefix=/views/`
- `spring.thymeleaf.suffix=.html`

Y nghia:

- App ket noi vao DB `store`
- Hibernate tu dong dong bo schema dua tren entity
- Khi controller tra ve `user/index`, Spring se tim `/views/user/index.html`

### `src/main/java/com/web/StoreApplication.java`

Entry point cua app. `SpringApplication.run(...)` khoi tao toan bo Spring context.

### `src/main/java/com/web/config/DatabaseConfiguration.java`

- Bat JPA repository voi `@EnableJpaRepositories(basePackages = {"com.web.repository"})`
- Bat transaction management

### `src/main/java/com/web/config/WebConfig.java`

- Cau hinh CORS mo cho `/**`
- Map static resource `/resources/**`
- Tang gioi han upload file bang `MultipartConfigElement`

### `src/main/java/com/web/config/WebSecurityConfig.java`

File quan trong nhat cua security:

- Tat CSRF
- Chen `CorsFilter`
- Cho phep:
  - `/api/authenticate`
  - `/api/register`
  - `/api/public/**`
- Bat buoc role:
  - `/api/admin/**` can `ROLE_ADMIN`
  - `/api/user/**` can `ROLE_USER` hoac `ROLE_ADMIN`
- Dang ky `JWTConfigurer` de chen filter JWT vao chuoi filter
- Cau hinh logout tai `/logout`

## 3. Mô hinh du lieu va bang database

### Nhom entity

#### `Authority.java`

- Dai dien quyen nguoi dung, vi du `ROLE_USER`, `ROLE_ADMIN`
- Duoc `User` tham chieu bang `authority_name`

#### `User.java`

- Bang `users`
- Thong tin tai khoan: `username`, `email`, `password`, `fullname`, `phone`, `address`
- Co trang thai kich hoat `actived`
- `activation_key` dung cho kich hoat email
- `userType` phan biet tai khoan EMAIL/GOOGLE
- Quan he:
  - `ManyToOne -> Authority`

#### `Category.java`

- Bang `category`
- Luu danh muc san pham

#### `Product.java`

- Bang `product`
- Luu thong tin san pham: ma, ten, anh banner, gia, mo ta, ton kho, da ban, xoa mem
- Quan he:
  - `ManyToOne -> Category`
  - `OneToMany -> ProductImage`
  - `OneToMany -> ProductComment`

#### `ProductImage.java`

- Luu danh sach anh phu cua mot san pham
- Thuong duoc tao sau khi upload len Cloudinary

#### `ProductComment.java`

- Binh luan cho san pham
- Thuong lien quan `Product` va `User`

#### `Status.java`

- Bang trang thai don hang
- Duoc `Invoice` tham chieu

#### `Invoice.java`

- Bang `invoice`
- Don hang tong
- Chua `createdDate`, `createdTime`, `totalAmount`, thong tin nguoi nhan, dia chi, ghi chu
- `payType` dung de biet co thanh toan MoMo hay khong
- Quan he:
  - `ManyToOne -> User`
  - `ManyToOne -> Status`

#### `InvoiceDetail.java`

- Bang `invoice_detail`
- Tung dong san pham trong don hang
- Quan he:
  - `ManyToOne -> Product`
  - `ManyToOne -> Invoice`

#### `HistoryPay.java`

- Luu lich su giao dich thanh toan, dac biet voi MoMo
- Noi `orderId`, `requestId` voi `Invoice`

#### `ImportProduct.java`

- Theo doi nhap kho san pham
- Admin dung module nay de tang ton kho

#### `Instruct.java`

- Bai viet/huong dan cham soc cay trong
- Hien thi o khu blog va trang instruction

#### `Province.java`, `Wards.java`

- Du lieu dia gioi hanh chinh
- Dung cho form dia chi giao hang

### So do quan he can nho

```text
Authority 1 --- n User
Category  1 --- n Product
Product   1 --- n ProductImage
Product   1 --- n ProductComment
User      1 --- n Invoice
Status    1 --- n Invoice
Invoice   1 --- n InvoiceDetail
Product   1 --- n InvoiceDetail
Invoice   1 --- n HistoryPay
```

## 4. Repository: app truy van database the nao

Du an khong co service layer tach rieng. Rat nhieu business logic goi thang `repository` tu `api/*`.

### Cac repository chinh

#### `UserRepository.java`

- Tim user theo `username`, `email`
- Tim user theo `activation_key`
- Loc user theo role
- Dem so admin

#### `AuthorityRepository.java`

- Lay role theo ten hoac id de gan cho user

#### `CategoryRepository.java`

- CRUD danh muc

#### `ProductRepository.java`

- Lay danh sach san pham chua xoa
- Loc theo category
- Tim theo tu khoa
- Lay san pham ban chay bang native query

#### `ProductImageRepository.java`

- Quan ly anh phu cua san pham

#### `ProductCommentRepository.java`

- Lay va luu binh luan san pham

#### `InvoiceRepository.java`

- Lay don theo user
- Loc don theo ngay, status, phuong thuc thanh toan
- Tinh doanh thu theo thang, ngay
- Dem don hoan thanh trong ngay

#### `InvoiceDetailRepository.java`

- Lay chi tiet cua mot don hang

#### `StatusRepository.java`

- Lay trang thai don hang theo id

#### `HistoryPayRepository.java`

- Kiem tra giao dich MoMo da ton tai hay chua

#### `ImportProductRepository.java`

- Luu lich su nhap kho

#### `InstructRepository.java`

- CRUD bai viet huong dan

#### `ProvinceRepository.java`, `WardsRepository.java`

- Lay du lieu dia chi

## 5. JWT, security va user context

### `dto/CustomUserDetails.java`

- Boc `User` thanh `UserDetails`
- Tra ve role tu `user.getAuthorities().getName()`

### `jwt/JwtTokenProvider.java`

- Tao JWT voi:
  - `subject = user.id`
  - `claim roles`
  - han 7 ngay
- Validate JWT
- Doc `Authentication` tu token

Luu y:

- `subject` khong phai username ma la `id` user
- `SecurityUtils.getCurrentUserLogin()` vi vay se lay ra chuoi id

### `jwt/JwtAuthenticationFilter.java`

- Doc header `Authorization`
- Cat bo prefix `Bearer `
- Validate token
- Lay `userId` tu JWT
- Nap lai user tu `UserRepository`
- Dat `Authentication` vao `SecurityContextHolder`

### `jwt/JWTConfigurer.java`

- Dang ky `JwtAuthenticationFilter` vao Spring Security filter chain

### `config/SecurityUtils.java`

- Lay principal hien tai tu `SecurityContext`
- Trong du an nay principal thuc chat la id user trong JWT

### `utils/UserUtils.java`

- Implement `UserDetailsService`
- Cung cap `getUserWithAuthority()` de lay user dang dang nhap
- Sinh ma kich hoat va mat khau ngau nhien

## 6. API nghiep vu chinh

### `api/UserApi.java`

Day la module account trung tam.

Chuc nang:

- `POST /api/login`
  - Tim user theo username
  - Kiem tra kich hoat/khoa
  - So khop mat khau bang `PasswordEncoder`
  - Tao JWT va tra `TokenDto`
- `POST /api/login/google`
  - Xac thuc Google token
  - Tao user moi neu chua ton tai
- `POST /api/regis`
  - Tao user moi
  - Encode password
  - Gan `ROLE_USER`
  - Tao `activation_key`
  - Gui email kich hoat
- `POST /api/active-account`
  - Kich hoat tai khoan bang email + ma
- `POST /api/forgot-password`
  - Tao mat khau moi va gui mail
- `POST /api/user/change-password`
- `POST /api/user/change-infor-user`
- `POST /api/user/user-logged`
- `GET /api/admin/get-user-by-role`
- `POST /api/admin/lockOrUnlockUser`

### `api/CategoryApi.java`

- CRUD danh muc
- Public co the lay danh sach danh muc de render menu loc san pham

### `api/ProductApi.java`

Module quan trong nhat cua man san pham.

Chuc nang:

- `GET /api/public/allproduct`
  - Lay tat ca san pham
  - Hoac loc theo category
- `GET /api/public/productByID`
  - Lay chi tiet mot san pham
- `GET /api/public/product-best-sell`
  - Lay top san pham ban chay
- `GET /api/public/product-by-param`
  - Tim kiem theo ten, ma, ten danh muc
- `GET /api/public/product-by-category-id`
  - Phan trang theo category
- `POST /api/public/search-full-product`
  - Loc nang cao theo khoang gia va danh muc
- `POST /api/admin/addOrUpdateproduct`
  - Tao hoac sua san pham
  - Tao them `ProductImage`
- `DELETE /api/admin/deleteProduct`
  - Xoa cung neu co the
  - Neu vuong rang buoc thi chuyen sang xoa mem `deleted=true`

### `api/ProductImageApi.java`

- CRUD hoac thao tac lien quan den anh san pham

### `api/productCommentApi.java`

- Them va lay binh luan san pham

### `api/InvoiceApi.java`

Module dat hang.

Luong `POST /api/user/create-invoice`:

1. Nhan `InvoiceDto`
2. Duyet tung `ProductPayment`
3. Doc `Product` tu DB
4. Kiem tra ton kho
5. Tinh tong tien
6. Cong them phi ship 30000
7. Neu thanh toan MoMo:
   - Kiem tra giao dich da ton tai chua
   - Goi MoMo de check transaction status
8. Tao `Invoice`
9. Tao tung `InvoiceDetail`
10. Tru `Product.quantity`
11. Tang `Product.quantitySold`
12. Neu la MoMo thi luu `HistoryPay`

Ngoai ra con:

- `GET /api/user/my-invoice`
- `GET /api/user/find-invoice-by-id`
- `GET /api/user/cancel-invoice`
- `GET /api/admin/all-invoice`
- `POST /api/admin/update-status-invoice`

### `api/InvoiceDetailApi.java`

- Lay danh sach dong san pham cua mot don

### `api/MomoApi.java`

- Tao URL thanh toan MoMo
- Kiem tra lai trang thai giao dich

No phoi hop voi:

- `config/Environment.java`
- `config/MoMoEndpoint.java`
- `config/PartnerInfo.java`
- `processor/*`
- `models/*`
- `constants/*`

### `api/UploadApi.java`

- Upload 1 anh hoac nhieu anh
- Goi `CloudinaryService`
- Tra ve URL public de frontend luu vao product/instruct

### `api/InstructApi.java`

- CRUD bai viet huong dan/cham soc cay

### `api/ImportProductApi.java`

- Nhap kho san pham
- Thuong vua luu `ImportProduct` vua tang so luong ton cua `Product`

### `api/StatusApi.java`

- Lay danh sach trang thai don hang cho frontend/admin

### `api/StatisticApi.java`

- Doanh thu theo nam
- Doanh thu thang hien tai
- So admin
- So san pham
- Doanh thu hom nay
- So don hoan thanh trong ngay

### `api/AddressApi.java`

- Lay province/ward cho form dia chi

### `api/AuthorityRest.java`

- Tra thong tin role/quyen cho admin hoac he thong

## 7. Tich hop ngoai he thong

### Mail

#### `config/MailSenderConfig.java`

- Tao bean mail sender
- Cau hinh SMTP

#### `utils/MailService.java`

- Gui email bat dong bo bang `@Async`
- Dung cho:
  - kich hoat tai khoan
  - quen mat khau

### Cloudinary

#### `config/CloudConfig.java`

- Tao bean `Cloudinary`

#### `utils/CloudinaryService.java`

- Chuyen `MultipartFile` thanh `File`
- Upload len Cloudinary
- Tra ve URL anh

### Google OAuth

#### `utils/GoogleOAuth2Service.java`

- Verify Google credential token
- `UserApi` dung no cho `login/google`

### MoMo

#### `config/Environment.java`, `MoMoEndpoint.java`, `PartnerInfo.java`

- Chon moi truong dev/prod
- Luu endpoint va partner info

#### `processor/*`

- Goi API MoMo theo tung loai request:
  - tao order
  - query status
  - refund
  - confirm
  - token binding

#### `models/*`

- DTO cho request/response voi MoMo

#### `constants/*`

- Enum, ma loi, tham so, log helper cho MoMo

## 8. Controller view: server tra trang nao

### `controller/user/AllViewUser.java`

File nay chi chiu trach nhiem map URL sang view name:

- `/index`, `/` -> `user/index`
- `/product` -> `user/product`
- `/detail` -> `user/detail`
- `/cart` -> `user/cart`
- `/checkout` -> `user/checkout`
- `/accounts` -> `user/accounts`
- `/instruction` -> `user/instruction`
- `/instruction-detail` -> `user/instruction-detail`
- `/login` -> `user/login`
- `/regis` -> `user/regis`
- `/forgot` -> `user/forgot`
- `/confirm` -> `user/confirm`
- `/payment` -> `user/payment`

No khong nap du lieu model phuc tap. Du lieu that duoc JS tai sau.

### `controller/admin/AllViewAdmin.java`

Map URL admin:

- `/admin/index`
- `/admin/product`
- `/admin/addproduct`
- `/admin/danhmuc`
- `/admin/addcategory`
- `/admin/invoice`
- `/admin/instruct`
- `/admin/addinstruct`
- `/admin/importproduct`
- `/admin/addimportproduct`
- `/admin/doanhthu`
- `/admin/taikhoan`

## 9. HTML view va cach du lieu hien ra man hinh

### Nguyen tac chung

Moi trang HTML thuong co:

- CSS/CDN
- import cac file JS chung va JS chuyen man
- `window.onload = function(){ ... }`

Chinh `window.onload` goi cac ham fetch API va do du lieu vao the co `id`.

### User views

#### `views/user/index.html`

- Trang chu
- Goi:
  - `loadMenu()`
  - `loadCategory()`
  - `loadProductIndex(0)`
  - `lastInstruct()`
  - `loadInstructIndex()`
  - `productBestSell()`

Y nghia:

- HTML chi dat san khung
- `product.js`, `category.js`, `instruct.js`, `main.js` se tu render noi dung that

#### `views/user/product.html`

- Trang danh sach san pham
- Co bo loc gia va danh muc
- Goi `loadCategorySelect()` va `loadProductSearch()`

#### `views/user/detail.html`

- Trang chi tiet san pham
- Thuong goi `loadAproduct()`
- Render:
  - thong tin san pham
  - gallery anh phu
  - san pham lien quan
  - binh luan

#### `views/user/cart.html`

- Hien gio hang doc tu `localStorage`

#### `views/user/checkout.html`

- Form dat hang
- Goi dia chi, user info, gio hang, MoMo/thuong

#### `views/user/accounts.html`

- Quan ly thong tin user va lich su don

#### `views/user/login.html`, `regis.html`, `forgot.html`, `confirm.html`

- Dang nhap, dang ky, quen mat khau, kich hoat tai khoan

#### `views/user/instruction.html`, `instruction-detail.html`

- Danh sach va chi tiet bai viet huong dan

#### `views/user/payment.html`

- Man lien quan den redirect/thanh toan

### Admin views

#### `views/admin/index.html`

- Dashboard tong hop

#### `views/admin/product.html`, `addproduct.html`

- Danh sach san pham va form tao/sua

#### `views/admin/danhmuc.html`, `addcategory.html`

- Quan ly danh muc

#### `views/admin/invoice.html`

- Quan ly don hang va cap nhat trang thai

#### `views/admin/instruct.html`, `addinstruct.html`

- Quan ly bai viet huong dan

#### `views/admin/importproduct.html`, `addimportproduct.html`

- Quan ly nhap kho

#### `views/admin/doanhthu.html`

- Bao cao doanh thu

#### `views/admin/taikhoan.html`

- Quan ly tai khoan nguoi dung

## 10. JavaScript: file nao lam gi

### Frontend user

#### `main.js`

- Dung `localStorage` luu `token`, `user`, `cartstore`
- Render menu, footer
- Hien so luong gio hang
- Logout
- Format tien te

#### `category.js`

- Load danh muc cho menu va bo loc

#### `product.js`

- Load danh sach san pham trang chu
- Load san pham ban chay
- Load chi tiet 1 san pham
- Tim kiem, loc theo category
- Loc nang cao theo gia + category
- Do du lieu vao HTML bang chuoi template

Day la file de xem neu ban muon hieu ro "JSON -> DOM" trong du an.

#### `cart.js`

- Quan ly gio hang trong `localStorage`
- Them san pham, xoa san pham, cap nhat so luong

#### `checkout.js`

- Tao payload dat hang
- Goi API tao don
- Goi API thanh toan MoMo neu can

#### `invoice.js`

- Tai lich su don, chi tiet don, huy don

#### `account.js`

- Tai thong tin user dang nhap
- Doi thong tin, doi mat khau

#### `comment.js`

- Tai va gui binh luan san pham

#### `instruct.js`

- Tai danh sach bai viet huong dan va bai viet chi tiet

#### `address.js`

- Tai tinh/thanh va phuong/xa

#### `price.js`

- Dieu khien slider loc gia

### Frontend admin

#### `admin/js/menu.js`

- Menu, kiem tra token va quyen admin

#### `admin/js/index.js`

- Dashboard admin

#### `admin/js/product.js`

- CRUD san pham
- Upload anh
- Gan danh muc

#### `admin/js/category.js`

- CRUD danh muc

#### `admin/js/invoice.js`

- Liet ke don hang
- Loc don
- Cap nhat trang thai

#### `admin/js/instruct.js`

- CRUD bai viet huong dan

#### `admin/js/importproduct.js`

- Nhap kho

#### `admin/js/doanhthu.js`

- Ve va hien thi du lieu doanh thu

#### `admin/js/taikhoan.js`

- Quan ly nguoi dung, khoa/mo khoa

## 11. Ba luong can nam chac

### Luong 1: xem danh sach san pham

```text
GET /product
-> AllViewUser.product()
-> tra views/user/product.html
-> product.html load js/product.js
-> window.onload goi loadProductSearch()
-> JS fetch /api/public/product-by-param
-> ProductApi.getProductIndexPage(...)
-> ProductRepository.findByParam(...)
-> JPA truy van MySQL
-> JSON tra ve frontend
-> JS noi chuoi HTML va set innerHTML
```

### Luong 2: dang nhap

```text
User submit form login
-> JS goi POST /api/login
-> UserApi.authenticate(...)
-> UserRepository.findByUsername(...)
-> PasswordEncoder.matches(...)
-> JwtTokenProvider.generateToken(...)
-> tra TokenDto { token, user }
-> frontend luu localStorage token + user
-> request sau gui Authorization: Bearer <token>
-> JwtAuthenticationFilter xac thuc
-> SecurityContext co user hien tai
```

### Luong 3: dat hang

```text
User them hang vao cart
-> cart luu trong localStorage
-> checkout.js tao InvoiceDto
-> POST /api/user/create-invoice
-> InvoiceApi kiem tra tung Product
-> tinh tong tien + phi ship
-> tao Invoice
-> tao InvoiceDetail
-> tru Product.quantity
-> tang Product.quantitySold
-> neu MoMo thi luu HistoryPay
-> frontend dieu huong sang xac nhan/thanh toan
```

## 12. Ban do file de tra cuu nhanh

### Config

- `src/main/resources/application.properties`
- `src/main/resources/environment.properties`
- `src/main/java/com/web/config/DatabaseConfiguration.java`
- `src/main/java/com/web/config/WebConfig.java`
- `src/main/java/com/web/config/WebSecurityConfig.java`
- `src/main/java/com/web/config/CorsFilter.java`
- `src/main/java/com/web/config/PasswordConfig.java`
- `src/main/java/com/web/config/MailSenderConfig.java`
- `src/main/java/com/web/config/CloudConfig.java`
- `src/main/java/com/web/config/Environment.java`
- `src/main/java/com/web/config/MoMoEndpoint.java`
- `src/main/java/com/web/config/PartnerInfo.java`
- `src/main/java/com/web/config/SecurityUtils.java`

### Controller view

- `src/main/java/com/web/controller/user/AllViewUser.java`
- `src/main/java/com/web/controller/admin/AllViewAdmin.java`

### Entity

- `src/main/java/com/web/entity/Authority.java`
- `src/main/java/com/web/entity/Category.java`
- `src/main/java/com/web/entity/HistoryPay.java`
- `src/main/java/com/web/entity/ImportProduct.java`
- `src/main/java/com/web/entity/Instruct.java`
- `src/main/java/com/web/entity/Invoice.java`
- `src/main/java/com/web/entity/InvoiceDetail.java`
- `src/main/java/com/web/entity/Product.java`
- `src/main/java/com/web/entity/ProductComment.java`
- `src/main/java/com/web/entity/ProductImage.java`
- `src/main/java/com/web/entity/Province.java`
- `src/main/java/com/web/entity/Status.java`
- `src/main/java/com/web/entity/User.java`
- `src/main/java/com/web/entity/Wards.java`

### Repository

- `src/main/java/com/web/repository/AuthorityRepository.java`
- `src/main/java/com/web/repository/CategoryRepository.java`
- `src/main/java/com/web/repository/HistoryPayRepository.java`
- `src/main/java/com/web/repository/ImportProductRepository.java`
- `src/main/java/com/web/repository/InstructRepository.java`
- `src/main/java/com/web/repository/InvoiceDetailRepository.java`
- `src/main/java/com/web/repository/InvoiceRepository.java`
- `src/main/java/com/web/repository/ProductCommentRepository.java`
- `src/main/java/com/web/repository/ProductImageRepository.java`
- `src/main/java/com/web/repository/ProductRepository.java`
- `src/main/java/com/web/repository/ProvinceRepository.java`
- `src/main/java/com/web/repository/StatusRepository.java`
- `src/main/java/com/web/repository/UserRepository.java`
- `src/main/java/com/web/repository/WardsRepository.java`

### API

- `src/main/java/com/web/api/AddressApi.java`
- `src/main/java/com/web/api/AuthorityRest.java`
- `src/main/java/com/web/api/CategoryApi.java`
- `src/main/java/com/web/api/ImportProductApi.java`
- `src/main/java/com/web/api/InstructApi.java`
- `src/main/java/com/web/api/InvoiceApi.java`
- `src/main/java/com/web/api/InvoiceDetailApi.java`
- `src/main/java/com/web/api/MomoApi.java`
- `src/main/java/com/web/api/ProductApi.java`
- `src/main/java/com/web/api/ProductImageApi.java`
- `src/main/java/com/web/api/StatisticApi.java`
- `src/main/java/com/web/api/StatusApi.java`
- `src/main/java/com/web/api/UploadApi.java`
- `src/main/java/com/web/api/UserApi.java`
- `src/main/java/com/web/api/productCommentApi.java`

### JWT + DTO + helper

- `src/main/java/com/web/jwt/JWTConfigurer.java`
- `src/main/java/com/web/jwt/JwtAuthenticationFilter.java`
- `src/main/java/com/web/jwt/JwtTokenProvider.java`
- `src/main/java/com/web/dto/CustomUserDetails.java`
- `src/main/java/com/web/utils/UserUtils.java`
- `src/main/java/com/web/utils/MailService.java`
- `src/main/java/com/web/utils/CloudinaryService.java`
- `src/main/java/com/web/utils/GoogleOAuth2Service.java`
- `src/main/java/com/web/utils/CommonPage.java`
- `src/main/java/com/web/utils/Contains.java`
- `src/main/java/com/web/utils/StatusUtils.java`

### User views

- `src/main/webapp/views/user/accounts.html`
- `src/main/webapp/views/user/cart.html`
- `src/main/webapp/views/user/checkout.html`
- `src/main/webapp/views/user/confirm.html`
- `src/main/webapp/views/user/detail.html`
- `src/main/webapp/views/user/forgot.html`
- `src/main/webapp/views/user/index.html`
- `src/main/webapp/views/user/instruction-detail.html`
- `src/main/webapp/views/user/instruction.html`
- `src/main/webapp/views/user/khung.html`
- `src/main/webapp/views/user/login.html`
- `src/main/webapp/views/user/payment.html`
- `src/main/webapp/views/user/product.html`
- `src/main/webapp/views/user/regis.html`

### Admin views

- `src/main/webapp/views/admin/addcategory.html`
- `src/main/webapp/views/admin/addimportproduct.html`
- `src/main/webapp/views/admin/addinstruct.html`
- `src/main/webapp/views/admin/addproduct.html`
- `src/main/webapp/views/admin/danhmuc.html`
- `src/main/webapp/views/admin/doanhthu.html`
- `src/main/webapp/views/admin/importproduct.html`
- `src/main/webapp/views/admin/index.html`
- `src/main/webapp/views/admin/instruct.html`
- `src/main/webapp/views/admin/invoice.html`
- `src/main/webapp/views/admin/product.html`
- `src/main/webapp/views/admin/taikhoan.html`

### User JS

- `src/main/webapp/js/account.js`
- `src/main/webapp/js/address.js`
- `src/main/webapp/js/cart.js`
- `src/main/webapp/js/category.js`
- `src/main/webapp/js/checkout.js`
- `src/main/webapp/js/comment.js`
- `src/main/webapp/js/instruct.js`
- `src/main/webapp/js/invoice.js`
- `src/main/webapp/js/main.js`
- `src/main/webapp/js/price.js`
- `src/main/webapp/js/product.js`

### Admin JS

- `src/main/webapp/admin/js/category.js`
- `src/main/webapp/admin/js/doanhthu.js`
- `src/main/webapp/admin/js/importproduct.js`
- `src/main/webapp/admin/js/index.js`
- `src/main/webapp/admin/js/instruct.js`
- `src/main/webapp/admin/js/invoice.js`
- `src/main/webapp/admin/js/menu.js`
- `src/main/webapp/admin/js/product.js`
- `src/main/webapp/admin/js/taikhoan.js`

## 13. Cach tu hoc repo nay cho dung

Neu ban muon hieu nhanh mot man hinh, dung cong thuc co dinh nay:

1. Mo file HTML cua man do
2. Xem `window.onload` goi ham JS nao
3. Mo file JS va tim endpoint `/api/...`
4. Mo file API tuong ung
5. Xem API goi repository nao
6. Xem repository query entity nao
7. Quay lai HTML de xem du lieu duoc do vao `id` nao

Vi du voi trang san pham:

1. `views/user/product.html`
2. `loadProductSearch()`
3. `js/product.js`
4. `api/ProductApi.java`
5. `repository/ProductRepository.java`
6. `entity/Product.java`

## 14. Ket luan ngan gon

Neu phai tom du an nay trong mot cau:

> Day la web ban nong san/cay giong viet bang Spring Boot, luu du lieu bang JPA/MySQL, bao ve API bang JWT, tra HTML bang view resolver, va render du lieu chu yeu bang JavaScript fetch REST API o frontend.
