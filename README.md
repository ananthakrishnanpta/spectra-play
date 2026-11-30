# Northline

A small electronics shop: React storefront on Vite, Spring Boot API, JWT sessions, role-based permissions, local product images, and Razorpay checkout.

## Run it

You need JDK 25 and Node 22.

```bash
cd ecommerce
./mvnw spring-boot:run
```

```bash
cd frontend
npm install
npm run dev
```

The shop is at http://127.0.0.1:43123. The dev server proxies `/api` and `/uploads` to the API on port 8080.

The API stores data in an H2 file at `ecommerce/data` and images in `ecommerce/uploads/products`. To use MySQL instead:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql
```

Create the `qshop_db` database first. Credentials come from `MYSQL_USER` and `MYSQL_PASSWORD` (defaults `root` / `12345`).

## Accounts

| Username | Email | Password | Role |
| --- | --- | --- | --- |
| anita | anita@northline.shop | Customer#12345 | Customer |
| ravi | ravi@northline.shop | Staff#12345 | Staff |
| meera | meera@northline.shop | Admin#12345 | Admin |

Registration always creates a customer. Admins change roles on the Users page.

## Permissions

| Permission | Customer | Staff | Admin |
| --- | --- | --- | --- |
| product:read | yes | yes | yes |
| product:write | | | yes |
| product:delete | | | yes |
| order:read | own orders | all orders | all orders |
| order:manage | | yes | yes |
| payment:create | yes | yes | yes |
| account:read | yes | yes | yes |
| user:read | | yes | yes |
| user:manage | | | yes |

The catalog GET stays public. Writes on the original product controller are gated in `SecurityConfig` so that controller is unchanged. New endpoints also use `@PreAuthorize`. The JWT only carries the user id; every request reloads roles and permissions, so a role change applies on the next call.

The storefront and the API use the same names: cart, order, product, badge, loyalty points, reward points, customer, staff, and admin.

## Razorpay

Set `RAZORPAY_KEY_ID` and `RAZORPAY_KEY_SECRET` before starting the API. Use Razorpay **test** keys while developing. Checkout creates the order on Razorpay, opens the Razorpay checkout for that amount, and marks the order paid only after the HMAC signature matches. Closing the checkout cancels the order and returns the stock. The key secret never goes to the browser. There is no local card form.

## Images

Admins upload JPG, PNG, or WebP (5 MB). Files land in `uploads/products` and are served from `/uploads/products/...`. Seed products use SVG covers written into that folder on first boot.
