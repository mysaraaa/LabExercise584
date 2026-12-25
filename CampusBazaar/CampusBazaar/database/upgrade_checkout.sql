-- Run once on an existing CampusBazaarDB database to add checkout columns to Orders.
-- Back up the database before applying.

ALTER TABLE Orders ADD COLUMN orderGroup VARCHAR(40);
ALTER TABLE Orders ADD COLUMN deliveryMethod VARCHAR(30) NOT NULL DEFAULT 'MEETUP';
ALTER TABLE Orders ADD COLUMN paymentMethod VARCHAR(30) NOT NULL DEFAULT 'MEETUP';
ALTER TABLE Orders ADD COLUMN recipientName VARCHAR(100);
ALTER TABLE Orders ADD COLUMN contactPhone VARCHAR(30);
ALTER TABLE Orders ADD COLUMN contactEmail VARCHAR(120);
ALTER TABLE Orders ADD COLUMN shippingAddress VARCHAR(350);
ALTER TABLE Orders ADD COLUMN deliveryFee DECIMAL(10,2) NOT NULL DEFAULT 0.00;
ALTER TABLE Orders ADD COLUMN buyerNotes VARCHAR(1000);
ALTER TABLE Orders ADD COLUMN orderStatus VARCHAR(30) NOT NULL DEFAULT 'PLACED';
