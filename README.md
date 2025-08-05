# 📚 Book Store Web Application

A Spring Boot MVC web application that allows users to browse, search, review, and purchase books.  
Admins can manage the catalog, categories, featured books, and inventory.

---

## 👤 Developed By
**Yael Seror**

---

## 🎥 Demo

[▶ Watch the demo video](https://drive.google.com/file/d/1hOFLT9jqkiJQzAh89iF4jxmNnbFkgE7f/view?usp=sharing)

The video demonstrates the core features of the application.

> ⚠️ The following features are implemented but not shown in the video:
> - **Out-of-Stock View (Admin Only)**: Admins can view and manage out-of-stock books.
> - **Book Edit Locking**: Prevents concurrent admin edits by locking the book while being edited.

---

## 🌟 Features

### 🔓 All Visitors
- Browse available books
- Search and filter the catalog
- View book details and reviews
- See recently viewed books (session-based)

### 👤 Registered Users
- Register and log in
- Add/edit/delete their own reviews
- Manage a shopping cart
- Place orders and view order history

### 🛠️ Admin Features
- Add/edit/remove books
- Manage categories (only delete if empty)
- Mark up to 6 books as “Featured” for homepage
- View and manage out-of-stock inventory

---

## 🔁 Book Deletion Logic

Deleting a book does **not** remove it from the database.  
Instead:
- Its inventory is set to `0`
- It becomes hidden from the catalog/search
- But remains visible in:
  - Past orders
  - Recently viewed books
  - Homepage (if featured)

---

## 🔒 Admin Edit Locking

When an admin opens the Edit Book page:
- That book is locked for others.
- Other admins are redirected to the book detail page with a message.
- The lock is released when the admin submits the form or leaves the page.

> 🕒 Future improvement: Add a timeout to release locks after inactivity.

---

## ⚙️ Tech Stack

- Spring Boot (MVC)
- Thymeleaf
- Spring Security
- JPA/Hibernate
- MySQL
- Bootstrap 5 (no custom CSS)

---

## 🛠️ Setup Instructions

1. Clone the repository
2. Import into your IDE
3. Set up a MySQL database (e.g. `ex4`)
4. In `application.properties`, add your **own credentials**:
   ```properties
   spring.datasource.username=YOUR_USERNAME
   spring.datasource.password=YOUR_PASSWORD
5. Optional: Import src/main/SQL/ex4.sql to pre-load data 
6. Run the application

---

## 📊 CartItem Table

Although CartItem represents a many-to-many relationship (Book <-> Cart), it includes an extra field: quantity.
This makes it a full entity responsible for:
- Tracking quantity
- Validating inventory 
- Managing cart state

---

## ✏️ Possible Enhancements

- Timeout-based unlock for long-open edit pages 
- Pagination and sorting in catalog 
- Admin dashboard / analytics

---

## 🐞🐞 Known Limitations

- No prevention of race conditions if two users buy the last copy at the same time 
- Admin edit lock has no timeout — a forgotten tab may lock a book indefinitely

---

## 🔐 Default Credentials

| Role  | Email           | Password |
|-------|-----------------|----------|
| Admin | admin@admin.com | 123456   |
| User  | egold@walla.com | 123456   |

Or register your own user

---

## 📌 Notes

- Max featured books: configurable in BookService.java 
- Java 17+ and Maven required 
- All UI uses Bootstrap classes only

---

Made with ❤️ for educational purposes.
