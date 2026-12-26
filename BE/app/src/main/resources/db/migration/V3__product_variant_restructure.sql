-- Tach Product (dong san pham, vd "NP WEATHERGUARD SIEU BONG") khoi gia/ton kho/SKU/trang thai
-- thuc su ban - cac thong tin nay chuyen xuong bang moi product_variant (1 product co the co
-- nhieu variant, vd khac Base mau va/hoac khac quy cach dong goi). Detail ky thuat (paint_detail/
-- tool_detail/chemical_detail) cung chuyen tu gan voi product sang gan voi variant, vi mau/dung
-- tich la thuoc tinh rieng cua tung variant chu khong phai cua ca dong san pham.
--
-- Chien luoc migrate du lieu: moi Product hien co duoc tao dung 1 ProductVariant "ban dau" mang
-- nguyen gia/ton kho/ma/giam gia/trang thai cu cua no, roi cac bang phu thuoc (detail table,
-- cart_item, wish_list) duoc tro lai variant do. order_item/purchase_order_item la snapshot
-- (khong co FK song dong toi Product) nen khong bi anh huong ve schema - chi them cot variant_id
-- de luu vet, khong bat buoc.

-- ========== 1. Tao bang product_variant ==========

CREATE TABLE product_variant (
    variant_id    VARCHAR(255) NOT NULL PRIMARY KEY,
    version       BIGINT,
    product_id    VARCHAR(255) NOT NULL,
    variant_label VARCHAR(255),
    pack_spec     VARCHAR(255),
    unit          VARCHAR(255),
    sku           VARCHAR(255) NOT NULL,
    price         NUMERIC(38,2) NOT NULL,
    quantity      INTEGER NOT NULL,
    discount      DOUBLE PRECISION,
    status        VARCHAR(20) NOT NULL,
    last_notified TIMESTAMP,
    create_at     TIMESTAMP NOT NULL,
    update_at     TIMESTAMP NOT NULL,
    CONSTRAINT fk_variant_product FOREIGN KEY (product_id) REFERENCES product(product_id)
);

CREATE INDEX idx_variant_product ON product_variant(product_id);
CREATE INDEX idx_variant_sku ON product_variant(sku);

-- ========== 2. Moi product hien co -> dung 1 variant ban dau ==========

INSERT INTO product_variant (
    variant_id, version, product_id, variant_label, pack_spec, unit,
    sku, price, quantity, discount, status, last_notified, create_at, update_at
)
SELECT
    gen_random_uuid()::text,
    0,
    p.product_id,
    NULL,
    NULL,
    NULL,
    p.product_code,
    p.product_price,
    p.product_quantity,
    COALESCE(p.discount, 0),
    COALESCE(p.product_status_type, 'ONLINE'),
    p.last_notified,
    p.create_at,
    p.update_at
FROM product p;

-- ========== 3. paint_detail: doi PK/FK tu product_id -> variant_id ==========

ALTER TABLE paint_detail ADD COLUMN variant_id VARCHAR(255);

UPDATE paint_detail pd
SET variant_id = pv.variant_id
FROM product_variant pv
WHERE pv.product_id = pd.product_id;

ALTER TABLE paint_detail DROP CONSTRAINT paint_detail_pkey;
ALTER TABLE paint_detail DROP COLUMN product_id;
ALTER TABLE paint_detail DROP COLUMN volume;
ALTER TABLE paint_detail ALTER COLUMN variant_id SET NOT NULL;
ALTER TABLE paint_detail ADD PRIMARY KEY (variant_id);
ALTER TABLE paint_detail ADD CONSTRAINT fk_paint_detail_variant FOREIGN KEY (variant_id) REFERENCES product_variant(variant_id);

-- ========== 4. tool_detail: doi PK/FK tu product_id -> variant_id ==========

ALTER TABLE tool_detail ADD COLUMN variant_id VARCHAR(255);

UPDATE tool_detail td
SET variant_id = pv.variant_id
FROM product_variant pv
WHERE pv.product_id = td.product_id;

ALTER TABLE tool_detail DROP CONSTRAINT tool_detail_pkey;
ALTER TABLE tool_detail DROP COLUMN product_id;
ALTER TABLE tool_detail ALTER COLUMN variant_id SET NOT NULL;
ALTER TABLE tool_detail ADD PRIMARY KEY (variant_id);
ALTER TABLE tool_detail ADD CONSTRAINT fk_tool_detail_variant FOREIGN KEY (variant_id) REFERENCES product_variant(variant_id);

-- ========== 5. chemical_detail: doi PK/FK tu product_id -> variant_id ==========

ALTER TABLE chemical_detail ADD COLUMN variant_id VARCHAR(255);

UPDATE chemical_detail cd
SET variant_id = pv.variant_id
FROM product_variant pv
WHERE pv.product_id = cd.product_id;

ALTER TABLE chemical_detail DROP CONSTRAINT chemical_detail_pkey;
ALTER TABLE chemical_detail DROP COLUMN product_id;
ALTER TABLE chemical_detail DROP COLUMN volume;
ALTER TABLE chemical_detail ALTER COLUMN variant_id SET NOT NULL;
ALTER TABLE chemical_detail ADD PRIMARY KEY (variant_id);
ALTER TABLE chemical_detail ADD CONSTRAINT fk_chemical_detail_variant FOREIGN KEY (variant_id) REFERENCES product_variant(variant_id);

-- ========== 6. cart_item: FK tu product_id -> variant_id ==========

ALTER TABLE cart_item ADD COLUMN variant_id VARCHAR(255);

UPDATE cart_item ci
SET variant_id = pv.variant_id
FROM product_variant pv
WHERE pv.product_id = ci.product_id;

ALTER TABLE cart_item DROP COLUMN product_id;
ALTER TABLE cart_item ALTER COLUMN variant_id SET NOT NULL;
ALTER TABLE cart_item ADD CONSTRAINT fk_cartitem_variant FOREIGN KEY (variant_id) REFERENCES product_variant(variant_id);

-- ========== 7. wish_list: FK tu product_id -> variant_id (giu unique (user_id, variant_id)) ==========

ALTER TABLE wish_list ADD COLUMN variant_id VARCHAR(255);

UPDATE wish_list wl
SET variant_id = pv.variant_id
FROM product_variant pv
WHERE pv.product_id = wl.product_id;

ALTER TABLE wish_list DROP COLUMN product_id;
ALTER TABLE wish_list ALTER COLUMN variant_id SET NOT NULL;
ALTER TABLE wish_list ADD CONSTRAINT fk_wishlist_variant FOREIGN KEY (variant_id) REFERENCES product_variant(variant_id);
ALTER TABLE wish_list ADD CONSTRAINT uq_wishlist_user_variant UNIQUE (user_id, variant_id);

-- ========== 8. order_item: them cot variant_id de luu vet (snapshot, khong phai FK) ==========

ALTER TABLE order_item ADD COLUMN variant_id VARCHAR(255);

UPDATE order_item oi
SET variant_id = pv.variant_id
FROM product_variant pv
WHERE pv.product_id = oi.product_id;

-- ========== 9. product: bo cac cot da chuyen xuong product_variant ==========

ALTER TABLE product DROP COLUMN product_code;
ALTER TABLE product DROP COLUMN product_quantity;
ALTER TABLE product DROP COLUMN discount;
ALTER TABLE product DROP COLUMN product_price;
ALTER TABLE product DROP COLUMN product_status_type;
ALTER TABLE product DROP COLUMN last_notified;

-- An toan: product_type truoc day khong bat buoc NOT NULL o DB; neu con dong nao bi null
-- (khong nen co trong du lieu that, vi code da luon set gia tri nay) thi lay theo category.
UPDATE product p
SET product_type = c.type
FROM category c
WHERE p.category_id = c.category_id
  AND p.product_type IS NULL;

ALTER TABLE product ALTER COLUMN product_type SET NOT NULL;
