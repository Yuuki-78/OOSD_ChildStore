-- Khởi tạo database childstore mới hoặc cập nhật database hiện có theo
-- mapping Salespoint/JPA hiện tại.
--
-- Database mới:
--   - Tự tạo schema childstore nếu schema chưa tồn tại.
--   - Tạo bộ bảng hiện tại của ứng dụng.
--   - Không chèn dữ liệu ứng dụng.
--
-- Database hiện có:
--   - Cần có bảng childstore.product.
--   - Giữ nguyên dữ liệu trong bảng product.
--   - Dừng lại nếu bảng ứng dụng cũ có dữ liệu.
--   - Xóa các bảng cũ rỗng.
--   - Tạo các bảng hiện tại còn thiếu.
--   - SQL này không sửa bảng product hiện có; hãy chạy ứng dụng một lần với
--     ddl-auto=update để Hibernate cập nhật bảng legacy đó.
--
-- Chạy SQL này một lần bằng tài khoản PostgreSQL có quyền tạo schema
-- childstore và các bảng. URL của ứng dụng phải giữ
-- currentSchema=childstore.

CREATE SCHEMA IF NOT EXISTS childstore AUTHORIZATION childstore;

DO $childstore_migration$
DECLARE
    table_name TEXT;
    row_count BIGINT;
    product_exists BOOLEAN;
    unknown_legacy_table_exists BOOLEAN := FALSE;
    obsolete_tables TEXT[] := ARRAY[
        'accountancy_entry',
        'charge_line',
        'charge_line$attached_charge_line',
        'multi_inventory_item',
        'order_line',
        'orders',
        'orders_attached_charge_lines',
        'orders_charge_lines',
        'orders_order_lines',
        'product_categories',
        'stock_import_record',
        'toy_product',
        'unique_inventory_item',
        'user_account',
        'user_account_roles'
    ];
BEGIN
    product_exists := to_regclass('childstore.product') IS NOT NULL;

    IF NOT product_exists THEN
        FOREACH table_name IN ARRAY obsolete_tables LOOP
            IF table_name <> 'product'
                AND to_regclass(format('%I.%I', 'childstore', table_name)) IS NOT NULL THEN
                unknown_legacy_table_exists := TRUE;
            END IF;
        END LOOP;

        IF unknown_legacy_table_exists THEN
            RAISE EXCEPTION
                'childstore.product is missing but legacy application tables exist; refusing to bootstrap an unknown schema';
        END IF;
    ELSE
        FOREACH table_name IN ARRAY obsolete_tables LOOP
            IF to_regclass(format('%I.%I', 'childstore', table_name)) IS NOT NULL THEN
                EXECUTE format(
                    'SELECT COUNT(*) FROM %I.%I',
                    'childstore',
                    table_name)
                    INTO row_count;

                IF row_count > 0 THEN
                    RAISE EXCEPTION
                        'Refusing to drop childstore.%: it contains % rows',
                        table_name,
                        row_count;
                END IF;
            END IF;
        END LOOP;

        FOREACH table_name IN ARRAY obsolete_tables LOOP
            EXECUTE format(
                'DROP TABLE IF EXISTS %I.%I CASCADE',
                'childstore',
                table_name);
        END LOOP;
    END IF;
END;
$childstore_migration$;

CREATE TABLE IF NOT EXISTS childstore.product (
    product_id VARCHAR PRIMARY KEY,
    dtype VARCHAR NOT NULL,
    name VARCHAR,
    price VARCHAR,
    metric SMALLINT,
    sku VARCHAR NOT NULL UNIQUE,
    status VARCHAR NOT NULL,
    category VARCHAR NOT NULL,
    brand VARCHAR NOT NULL,
    min_age INTEGER NOT NULL,
    max_age INTEGER,
    low_stock_threshold INTEGER NOT NULL,
    material VARCHAR,
    safety_warning VARCHAR,
    description VARCHAR
);

CREATE TABLE IF NOT EXISTS childstore.user_account (
    user_account_id VARCHAR PRIMARY KEY,
    username VARCHAR NOT NULL UNIQUE,
    value VARCHAR,
    enabled BOOLEAN NOT NOT NULL,
    firstname VARCHAR,
    lastname VARCHAR,
    email VARCHAR
);

CREATE TABLE IF NOT EXISTS childstore.user_account_roles (
    user_account_user_account_id VARCHAR NOT NULL,
    name VARCHAR,
    CONSTRAINT fk_user_account_roles_account
        FOREIGN KEY (user_account_user_account_id)
        REFERENCES childstore.user_account(user_account_id)
);

CREATE TABLE IF NOT EXISTS childstore.unique_inventory_item (
    inventory_item_id VARCHAR PRIMARY KEY,
    product_product_id VARCHAR NOT NULL UNIQUE,
    quantity_amount NUMERIC,
    quantity_metric SMALLINT,
    CONSTRAINT fk_unique_inventory_product
        FOREIGN KEY (product_product_id)
        REFERENCES childstore.product(product_id)
);

CREATE TABLE IF NOT EXISTS childstore.stock_import_record (
    id UUID PRIMARY KEY,
    import_code VARCHAR(40) NOT NULL UNIQUE,
    product_id VARCHAR NOT NULL,
    imported_by VARCHAR(100) NOT NULL,
    quantity INTEGER NOT NULL,
    imported_at TIMESTAMP NOT NULL,
    note VARCHAR(255),
    CONSTRAINT fk_stock_import_product
        FOREIGN KEY (product_id)
        REFERENCES childstore.product(product_id)
);

CREATE TABLE IF NOT EXISTS childstore.orders (
    order_id VARCHAR PRIMARY KEY,
    user_account_id VARCHAR,
    date_created TIMESTAMP,
    order_status VARCHAR,
    payment_method OID
);

CREATE TABLE IF NOT EXISTS childstore.order_line (
    order_line_id VARCHAR PRIMARY KEY,
    product_id VARCHAR,
    product_name VARCHAR,
    price VARCHAR,
    quantity_amount NUMERIC,
    quantity_metric SMALLINT
);

CREATE TABLE IF NOT EXISTS childstore.orders_order_lines (
    order_order_id VARCHAR NOT NULL,
    order_lines_order_line_id VARCHAR NOT NULL,
    PRIMARY KEY (order_order_id, order_lines_order_line_id),
    CONSTRAINT fk_orders_order_lines_order
        FOREIGN KEY (order_order_id)
        REFERENCES childstore.orders(order_id),
    CONSTRAINT fk_orders_order_lines_line
        FOREIGN KEY (order_lines_order_line_id)
        REFERENCES childstore.order_line(order_line_id)
);

-- Bộ bảng hiện tại đã được tạo. Với bảng product legacy hiện có, hãy chạy
-- ứng dụng một lần với ddl-auto=update để Hibernate sửa bảng đó theo
-- mapping Salespoint/JPA hiện tại.
