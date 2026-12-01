ALTER TABLE categories
    ADD COLUMN created_at TIMESTAMPTZ,
    ADD COLUMN created_by VARCHAR(254),
    ADD COLUMN updated_at TIMESTAMPTZ,
    ADD COLUMN updated_by VARCHAR(254);
ALTER TABLE categories ALTER COLUMN created_at SET DEFAULT CURRENT_TIMESTAMP;

ALTER TABLE products
    ADD COLUMN created_by VARCHAR(254),
    ADD COLUMN updated_at TIMESTAMPTZ,
    ADD COLUMN updated_by VARCHAR(254);

ALTER TABLE orders
    ADD COLUMN created_by VARCHAR(254),
    ADD COLUMN updated_at TIMESTAMPTZ,
    ADD COLUMN updated_by VARCHAR(254);

ALTER TABLE backoffice_users
    ADD COLUMN created_by VARCHAR(254),
    ADD COLUMN updated_at TIMESTAMPTZ,
    ADD COLUMN updated_by VARCHAR(254);

ALTER TABLE roles
    ADD COLUMN created_at TIMESTAMPTZ,
    ADD COLUMN created_by VARCHAR(254),
    ADD COLUMN updated_at TIMESTAMPTZ,
    ADD COLUMN updated_by VARCHAR(254);
ALTER TABLE roles ALTER COLUMN created_at SET DEFAULT CURRENT_TIMESTAMP;

ALTER TABLE backoffice_user_roles
    ADD COLUMN created_at TIMESTAMPTZ,
    ADD COLUMN created_by VARCHAR(254),
    ADD COLUMN updated_at TIMESTAMPTZ,
    ADD COLUMN updated_by VARCHAR(254);
ALTER TABLE backoffice_user_roles ALTER COLUMN created_at SET DEFAULT CURRENT_TIMESTAMP;

CREATE FUNCTION set_row_audit_fields() RETURNS trigger
LANGUAGE plpgsql
AS $$
DECLARE
    actor_email TEXT := NULLIF(current_setting('althea.actor_email', true), '');
BEGIN
    IF TG_OP = 'INSERT' THEN
        NEW.created_at := CURRENT_TIMESTAMP;
        NEW.created_by := actor_email;
    ELSE
        NEW.created_at := OLD.created_at;
        NEW.created_by := OLD.created_by;
    END IF;

    NEW.updated_at := CURRENT_TIMESTAMP;
    NEW.updated_by := actor_email;
    RETURN NEW;
END;
$$;

CREATE TRIGGER categories_audit
    BEFORE INSERT OR UPDATE ON categories
    FOR EACH ROW EXECUTE FUNCTION set_row_audit_fields();

CREATE TRIGGER products_audit
    BEFORE INSERT OR UPDATE ON products
    FOR EACH ROW EXECUTE FUNCTION set_row_audit_fields();

CREATE TRIGGER orders_audit
    BEFORE INSERT OR UPDATE ON orders
    FOR EACH ROW EXECUTE FUNCTION set_row_audit_fields();

CREATE TRIGGER backoffice_users_audit
    BEFORE INSERT OR UPDATE ON backoffice_users
    FOR EACH ROW EXECUTE FUNCTION set_row_audit_fields();

CREATE TRIGGER roles_audit
    BEFORE INSERT OR UPDATE ON roles
    FOR EACH ROW EXECUTE FUNCTION set_row_audit_fields();

CREATE TRIGGER backoffice_user_roles_audit
    BEFORE INSERT OR UPDATE ON backoffice_user_roles
    FOR EACH ROW EXECUTE FUNCTION set_row_audit_fields();
