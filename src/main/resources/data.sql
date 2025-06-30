-- Insertamos un carrito para el usuario 101
INSERT INTO CART (USER_ID, EMAIL, CREATION_DATE)
VALUES (1, 'user@gmail.com', '2025-06-01');

-- Insertamos ítems dentro de ese carrito
INSERT INTO CARTITEM (DATE, QUANTITY, PRODUCT_ID, PRODUCT_NAME, PRICE, CART_ID, ACTIVE)
VALUES ('2025-06-01', 5, 1, 'Caramelos', 1500.0, 1, true),
       ('2025-06-01', 2, 2, 'Martillo', 2500.0, 1, true),
       ('2025-06-02', 1, 3, 'licuadora', 55500.0, 1, true);
