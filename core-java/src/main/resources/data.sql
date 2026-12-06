-- password: admin123 / budi123 (MD5)
INSERT INTO users (username, password, role) VALUES ('admin', '0192023a7bbd73250516f069df18b500', 'ADMIN');
INSERT INTO users (username, password, role) VALUES ('budi',  '9c5fa085ce256c7c598f6710584ab25d', 'MEMBER');

INSERT INTO books (title, author, year, cover) VALUES ('The Pragmatic Programmer', 'Andrew Hunt & David Thomas', 1999, 'pragmatic.svg');
INSERT INTO books (title, author, year, cover) VALUES ('Clean Code', 'Robert C. Martin', 2008, 'cleancode.svg');
INSERT INTO books (title, author, year, cover) VALUES ('Design Patterns', 'Erich Gamma et al.', 1994, 'designpatterns.svg');
INSERT INTO books (title, author, year, cover) VALUES ('Refactoring', 'Martin Fowler', 1999, 'refactoring.svg');
INSERT INTO books (title, author, year, cover) VALUES ('The Phoenix Project', 'Gene Kim', 2013, 'phoenix.svg');
INSERT INTO books (title, author, year, cover) VALUES ('Domain-Driven Design', 'Eric Evans', 2003, 'ddd.svg');

INSERT INTO reviews (book_id, username, rating, comment) VALUES (1, 'budi', 5, 'A must-read for every developer.');
INSERT INTO reviews (book_id, username, rating, comment) VALUES (2, 'admin', 4, 'Great principles, a bit long in places.');

-- Data member fiktif
INSERT INTO members (username, full_name, email, phone, address) VALUES ('admin', 'Alex Admin', 'alex.admin@pustakaku.test', '+62 811-0000-0001', '1 Library Street');
INSERT INTO members (username, full_name, email, phone, address) VALUES ('budi', 'Budi Reader', 'budi.reader@pustakaku.test', '+62 811-0000-0002', '2 Reading Lane');
