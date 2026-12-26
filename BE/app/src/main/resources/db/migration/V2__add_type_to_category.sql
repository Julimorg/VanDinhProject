-- Them cot "type" vao category de lam discriminator cho product (quyet dinh product thuoc
-- category nao se co detail-table nao: paint_detail/tool_detail/chemical_detail, hoac khong co
-- detail nao - OTHER). Truoc thay doi nay, category khong co quan he ro rang voi loai san pham.
--
-- Chien luoc backfill: khong doan ten category bang tay (rui ro sai), ma suy ra type cua moi
-- category tu chinh du lieu that cua no - lay product_type xuat hien nhieu nhat trong cac product
-- dang thuoc category do. Category khong co product nao thi mac dinh OTHER (an toan, khong lam
-- vo logic nao dang chay). Luu y: Hibernate SpringPhysicalNamingStrategy chuyen ten entity/field
-- sang snake_case + lowercase, nen ten bang/cot thuc te trong DB la "category"/"product" (khong
-- phai "Category"/"Product") va "category_id"/"product_type" (khong phai "categoryId").

ALTER TABLE category ADD COLUMN type VARCHAR(20);

WITH category_type_counts AS (
    SELECT
        p.category_id,
        p.product_type,
        COUNT(*) AS cnt
    FROM product p
    GROUP BY p.category_id, p.product_type
),
category_dominant_type AS (
    SELECT DISTINCT ON (category_id)
        category_id,
        product_type
    FROM category_type_counts
    ORDER BY category_id, cnt DESC
)
UPDATE category c
SET type = cdt.product_type
FROM category_dominant_type cdt
WHERE cdt.category_id = c.category_id;

UPDATE category SET type = 'OTHER' WHERE type IS NULL;

ALTER TABLE category ALTER COLUMN type SET NOT NULL;
