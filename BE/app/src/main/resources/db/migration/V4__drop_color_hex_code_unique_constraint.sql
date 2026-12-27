-- Truoc khi dung Flyway, Color.hexCode co luc duoc khai bao @Column(unique = true) va
-- ddl-auto=update da tao mot unique constraint that su trong DB cho cot nay. Entity hien tai
-- khong con khai bao unique nua, nhung constraint cu van con ton tai (khong migration nao tung
-- xoa no), nen Excel import van bi chan boi loi DB-level "duplicate key value violates unique
-- constraint" khi 2 mau o 2 NCC khac nhau trung hex - du validation o tang ung dung da bo check
-- nay roi. Ten constraint do Hibernate tu sinh nen co the khac nhau giua cac moi truong, vi vay
-- tim va xoa dong thay vi hardcode ten.
DO $$
DECLARE
    constraint_name text;
BEGIN
    FOR constraint_name IN
        SELECT con.conname
        FROM pg_constraint con
        JOIN pg_class rel ON rel.oid = con.conrelid
        JOIN pg_attribute att ON att.attrelid = rel.oid AND att.attnum = ANY(con.conkey)
        WHERE rel.relname = 'color'
          AND con.contype = 'u'
          AND att.attname = 'hex_code'
    LOOP
        EXECUTE format('ALTER TABLE color DROP CONSTRAINT %I', constraint_name);
    END LOOP;
END $$;
