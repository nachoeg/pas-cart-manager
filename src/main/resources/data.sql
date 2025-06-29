-- Insertamos un carrito para el usuario 101
INSERT INTO CART (USER_ID, EMAIL, CREATION_DATE)
VALUES (101, 'user@gmail.com', '2025-06-01');

-- Insertamos ítems dentro de ese carrito
INSERT INTO CARTITEM (DATE, QUANTITY, PRODUCT_ID, PRODUCT_NAME, PRICE, CART_ID, ACTIVE)
VALUES ('2025-06-01', 2, 1001, 'Mouse Logitech M185', 4999.99, 1, true),
       ('2025-06-01', 1, 1002, 'Teclado Redragon Kumara', 9999.00, 1, true),
       ('2025-06-02', 3, 1003, 'Auriculares JBL Tune 500', 7999.00, 1, true);
