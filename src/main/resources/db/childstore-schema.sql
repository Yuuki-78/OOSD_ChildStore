CREATE SCHEMA IF NOT EXISTS childstore;
SET search_path TO childstore, public;

CREATE TABLE IF NOT EXISTS user_account (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    username VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(150) NOT NULL,
    role VARCHAR(30) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT ck_user_account_username_nonblank CHECK (length(btrim(username)) > 0),
    CONSTRAINT ck_user_account_full_name_nonblank CHECK (length(btrim(full_name)) > 0),
    CONSTRAINT ck_user_account_role CHECK (role IN ('ROLE_MANAGER', 'ROLE_STAFF'))
);

CREATE TABLE IF NOT EXISTS toy_product (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    sku VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(150) NOT NULL,
    price_vnd BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    category VARCHAR(30) NOT NULL,
    brand VARCHAR(80) NOT NULL,
    min_age INTEGER NOT NULL,
    max_age INTEGER,
    low_stock_threshold INTEGER NOT NULL DEFAULT 5,
    material VARCHAR(100),
    safety_warning VARCHAR(255),
    description VARCHAR(1000),
    CONSTRAINT ck_toy_product_sku CHECK (
        length(sku) BETWEEN 3 AND 30 AND sku = upper(btrim(sku))
    ),
    CONSTRAINT ck_toy_product_name_nonblank CHECK (length(btrim(name)) > 0),
    CONSTRAINT ck_toy_product_price_positive CHECK (price_vnd > 0),
    CONSTRAINT ck_toy_product_status CHECK (status IN ('ACTIVE', 'DISCONTINUED')),
    CONSTRAINT ck_toy_product_category CHECK (
        category IN ('ASSEMBLY', 'DOLL', 'EDUCATIONAL')
    ),
    CONSTRAINT ck_toy_product_brand_nonblank CHECK (length(btrim(brand)) > 0),
    CONSTRAINT ck_toy_product_age_range CHECK (
        min_age >= 0 AND (max_age IS NULL OR max_age >= min_age)
    ),
    CONSTRAINT ck_toy_product_low_stock_threshold CHECK (low_stock_threshold >= 0)
);

CREATE TABLE IF NOT EXISTS unique_inventory_item (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    product_id UUID NOT NULL UNIQUE
        REFERENCES toy_product (id) ON DELETE RESTRICT,
    quantity INTEGER NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT ck_inventory_quantity_nonnegative CHECK (quantity >= 0),
    CONSTRAINT ck_inventory_version_nonnegative CHECK (version >= 0)
);

CREATE TABLE IF NOT EXISTS stock_import_record (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    import_code VARCHAR(40) NOT NULL UNIQUE,
    product_id UUID NOT NULL
        REFERENCES toy_product (id) ON DELETE RESTRICT,
    imported_by UUID NOT NULL
        REFERENCES user_account (id) ON DELETE RESTRICT,
    quantity INTEGER NOT NULL,
    imported_at TIMESTAMP NOT NULL DEFAULT LOCALTIMESTAMP,
    note VARCHAR(255),
    CONSTRAINT ck_stock_import_code_nonblank CHECK (length(btrim(import_code)) > 0),
    CONSTRAINT ck_stock_import_quantity_positive CHECK (quantity >= 1)
);

CREATE TABLE IF NOT EXISTS orders (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    order_code VARCHAR(40) NOT NULL UNIQUE,
    user_account_id UUID NOT NULL
        REFERENCES user_account (id) ON DELETE RESTRICT,
    created_at TIMESTAMP NOT NULL DEFAULT LOCALTIMESTAMP,
    status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    payment_method_type VARCHAR(30) NOT NULL,
    payment_reference VARCHAR(80),
    total_vnd BIGINT NOT NULL,
    CONSTRAINT ck_orders_code_nonblank CHECK (length(btrim(order_code)) > 0),
    CONSTRAINT ck_orders_status CHECK (
        status IN ('OPEN', 'PAID', 'COMPLETED', 'CANCELED')
    ),
    CONSTRAINT ck_orders_payment_type CHECK (
        payment_method_type IN ('CASH', 'CARD_TRANSFER')
    ),
    CONSTRAINT ck_orders_payment_reference CHECK (
        payment_method_type = 'CARD_TRANSFER' OR payment_reference IS NULL
    ),
    CONSTRAINT ck_orders_completed_card_reference CHECK (
        status <> 'COMPLETED'
        OR payment_method_type <> 'CARD_TRANSFER'
        OR payment_reference IS NOT NULL
    ),
    CONSTRAINT ck_orders_total_positive CHECK (total_vnd > 0)
);

CREATE TABLE IF NOT EXISTS order_line (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    order_id UUID NOT NULL
        REFERENCES orders (id) ON DELETE RESTRICT,
    product_id UUID NOT NULL
        REFERENCES toy_product (id) ON DELETE RESTRICT,
    product_name_snapshot VARCHAR(150) NOT NULL,
    unit_price_snapshot BIGINT NOT NULL,
    quantity INTEGER NOT NULL,
    line_total_vnd BIGINT NOT NULL,
    CONSTRAINT uk_order_line_order_product UNIQUE (order_id, product_id),
    CONSTRAINT ck_order_line_product_name_nonblank
        CHECK (length(btrim(product_name_snapshot)) > 0),
    CONSTRAINT ck_order_line_unit_price_positive CHECK (unit_price_snapshot > 0),
    CONSTRAINT ck_order_line_quantity_positive CHECK (quantity >= 1),
    CONSTRAINT ck_order_line_total CHECK (
        line_total_vnd = unit_price_snapshot * quantity
    )
);

CREATE INDEX IF NOT EXISTS idx_toy_product_filter
    ON toy_product (status, category, brand);
CREATE INDEX IF NOT EXISTS idx_import_imported_at
    ON stock_import_record (imported_at DESC);
CREATE INDEX IF NOT EXISTS idx_import_product_time
    ON stock_import_record (product_id, imported_at DESC);
CREATE INDEX IF NOT EXISTS idx_orders_user_created
    ON orders (user_account_id, created_at DESC, id DESC);
CREATE INDEX IF NOT EXISTS idx_orders_created_at
    ON orders (created_at DESC, id DESC);

CREATE OR REPLACE FUNCTION prevent_stock_import_mutation()
RETURNS TRIGGER
LANGUAGE plpgsql
SET search_path = childstore, pg_temp
AS $$
BEGIN
    RAISE EXCEPTION 'Stock import records are immutable';
END;
$$;

DROP TRIGGER IF EXISTS trg_stock_import_immutable ON stock_import_record;
CREATE TRIGGER trg_stock_import_immutable
    BEFORE UPDATE OR DELETE ON stock_import_record
    FOR EACH ROW EXECUTE FUNCTION prevent_stock_import_mutation();

CREATE OR REPLACE FUNCTION enforce_order_status_transition()
RETURNS TRIGGER
LANGUAGE plpgsql
SET search_path = childstore, pg_temp
AS $$
BEGIN
    IF NEW.status = OLD.status
       OR (OLD.status = 'OPEN' AND NEW.status IN ('PAID', 'CANCELED'))
       OR (OLD.status = 'PAID' AND NEW.status = 'COMPLETED') THEN
        RETURN NEW;
    END IF;

    RAISE EXCEPTION 'Invalid order status transition: % -> %', OLD.status, NEW.status;
END;
$$;

DROP TRIGGER IF EXISTS trg_order_status_transition ON orders;
CREATE TRIGGER trg_order_status_transition
    BEFORE UPDATE OF status ON orders
    FOR EACH ROW EXECUTE FUNCTION enforce_order_status_transition();

CREATE OR REPLACE FUNCTION validate_order_line_total()
RETURNS TRIGGER
LANGUAGE plpgsql
SET search_path = childstore, pg_temp
AS $$
DECLARE
    target_order_id UUID;
    stored_total BIGINT;
    calculated_total NUMERIC;
BEGIN
    IF TG_TABLE_NAME = 'orders' THEN
        target_order_id := COALESCE(NEW.id, OLD.id);
    ELSE
        target_order_id := COALESCE(NEW.order_id, OLD.order_id);
    END IF;

    SELECT total_vnd
      INTO stored_total
      FROM orders
     WHERE id = target_order_id;

    IF NOT FOUND THEN
        RETURN NULL;
    END IF;

    SELECT COALESCE(SUM(line_total_vnd), 0)
      INTO calculated_total
      FROM order_line
     WHERE order_id = target_order_id;

    IF stored_total <> calculated_total THEN
        RAISE EXCEPTION
            'Order total mismatch for %: stored %, line sum %',
            target_order_id, stored_total, calculated_total;
    END IF;

    RETURN NULL;
END;
$$;

DROP TRIGGER IF EXISTS trg_orders_total_consistency ON orders;
CREATE CONSTRAINT TRIGGER trg_orders_total_consistency
    AFTER INSERT OR UPDATE OF total_vnd ON orders
    DEFERRABLE INITIALLY DEFERRED
    FOR EACH ROW EXECUTE FUNCTION validate_order_line_total();

DROP TRIGGER IF EXISTS trg_order_lines_total_consistency ON order_line;
CREATE CONSTRAINT TRIGGER trg_order_lines_total_consistency
    AFTER INSERT OR UPDATE OR DELETE ON order_line
    DEFERRABLE INITIALLY DEFERRED
    FOR EACH ROW EXECUTE FUNCTION validate_order_line_total();
