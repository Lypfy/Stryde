-- Run from the repository root so the CSV path resolves correctly:
-- psql -X -h localhost -U postgres -d stryde -f scripts/import_nike_vn.sql
-- Preview without saving: add -v commit_import=false.
-- Import one product only: add -v source_key=XJpVEVLa.
\set ON_ERROR_STOP on
\encoding UTF8

\if :{?source_key}
\else
  \set source_key ''
\endif
\if :{?commit_import}
\else
  \set commit_import true
\endif

BEGIN;

CREATE TEMP TABLE nike_csv (
    source_product_key text,
    source_style_code text,
    source_color_code text,
    product_name text,
    description text,
    brand text,
    category text,
    color text,
    eu_size integer,
    base_price numeric(12,2),
    price_adjustment numeric(12,2),
    stock_quantity integer,
    image_url text,
    source_url text,
    gtin text
) ON COMMIT DROP;

\copy nike_csv FROM 'target/nike-vn/stryde-variants.csv' WITH (FORMAT csv, HEADER true, ENCODING 'UTF8')

CREATE TEMP TABLE nike_rows ON COMMIT DROP AS
SELECT *, btrim(color) || ' [Nike ' || source_color_code || ']' AS color_name
FROM nike_csv
WHERE :'source_key' = '' OR source_product_key = :'source_key';

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM nike_rows) THEN
        RAISE EXCEPTION 'No rows matched source_key';
    END IF;
END $$;

CREATE UNIQUE INDEX ON nike_rows (source_product_key, lower(color_name), eu_size);

SELECT count(DISTINCT source_product_key) AS source_products,
       count(*) AS source_variants
FROM nike_rows;

-- Keep the source key so repeat imports use the same product, even if its name changes.
CREATE TABLE IF NOT EXISTS public.nike_import_products (
    source_product_key text PRIMARY KEY,
    productid bigint NOT NULL UNIQUE REFERENCES public.products (productid) ON DELETE CASCADE
);

LOCK TABLE public.brands, public.categories, public.colors, public.sizes,
    public.products, public.nike_import_products, public.category_product,
    public.productimages, public.productvariants IN SHARE ROW EXCLUSIVE MODE;

INSERT INTO public.brands (name, active)
SELECT DISTINCT r.brand, true FROM nike_rows r
WHERE NOT EXISTS (SELECT 1 FROM public.brands b WHERE lower(btrim(b.name)) = lower(btrim(r.brand)));

INSERT INTO public.categories (name, active)
SELECT DISTINCT r.category, true FROM nike_rows r
WHERE NOT EXISTS (SELECT 1 FROM public.categories c WHERE lower(btrim(c.name)) = lower(btrim(r.category)));

INSERT INTO public.colors (name, active)
SELECT DISTINCT r.color_name, true FROM nike_rows r
WHERE NOT EXISTS (SELECT 1 FROM public.colors c WHERE lower(btrim(c.name)) = lower(r.color_name));

INSERT INTO public.sizes (sizevalue, active)
SELECT DISTINCT r.eu_size, true FROM nike_rows r
WHERE NOT EXISTS (SELECT 1 FROM public.sizes s WHERE s.sizevalue = r.eu_size);

DO $$
DECLARE
    item record;
    new_product_id bigint;
    new_image_id bigint;
BEGIN
    FOR item IN
        SELECT DISTINCT ON (r.source_product_key) r.*, b.brandid
        FROM nike_rows r
        JOIN LATERAL (
            SELECT brandid FROM public.brands
            WHERE lower(btrim(name)) = lower(btrim(r.brand))
            ORDER BY active DESC NULLS LAST, brandid LIMIT 1
        ) b ON true
        WHERE NOT EXISTS (
            SELECT 1 FROM public.nike_import_products m WHERE m.source_product_key = r.source_product_key
        )
        ORDER BY r.source_product_key, length(r.product_name), r.source_style_code, r.eu_size
    LOOP
        INSERT INTO public.products (name, description, baseprice, active, brandid)
        VALUES (item.product_name, item.description, item.base_price, true, item.brandid)
        RETURNING productid INTO new_product_id;

        INSERT INTO public.nike_import_products (source_product_key, productid)
        VALUES (item.source_product_key, new_product_id);
    END LOOP;

    INSERT INTO public.category_product (productid, categoryid)
    SELECT DISTINCT m.productid, c.categoryid
    FROM nike_rows r
    JOIN public.nike_import_products m USING (source_product_key)
    JOIN LATERAL (
        SELECT categoryid FROM public.categories
        WHERE lower(btrim(name)) = lower(btrim(r.category))
        ORDER BY active DESC NULLS LAST, categoryid LIMIT 1
    ) c ON true
    WHERE NOT EXISTS (
        SELECT 1 FROM public.category_product cp
        WHERE cp.productid = m.productid AND cp.categoryid = c.categoryid
    );

    FOR item IN
        SELECT r.*, m.productid, c.colorid, s.sizeid
        FROM nike_rows r
        JOIN public.nike_import_products m USING (source_product_key)
        JOIN LATERAL (
            SELECT colorid FROM public.colors WHERE lower(btrim(name)) = lower(r.color_name)
            ORDER BY active DESC NULLS LAST, colorid LIMIT 1
        ) c ON true
        JOIN LATERAL (
            SELECT sizeid FROM public.sizes WHERE sizevalue = r.eu_size
            ORDER BY active DESC NULLS LAST, sizeid LIMIT 1
        ) s ON true
        WHERE NOT EXISTS (
            SELECT 1 FROM public.productvariants v
            WHERE v.productid = m.productid AND v.colorid = c.colorid AND v.sizeid = s.sizeid
        )
    LOOP
        INSERT INTO public.productimages (imageurl, active)
        VALUES (item.image_url, true)
        RETURNING imageid INTO new_image_id;

        INSERT INTO public.productvariants (productid, colorid, sizeid, imageid, priceadjustment, stockquantity, active)
        VALUES (item.productid, item.colorid, item.sizeid, new_image_id, item.price_adjustment, item.stock_quantity, true);
    END LOOP;
END $$;

SELECT count(DISTINCT m.productid) AS mapped_products,
       count(v.variantid) AS variants_in_database
FROM public.nike_import_products m
JOIN (SELECT DISTINCT source_product_key FROM nike_rows) r USING (source_product_key)
LEFT JOIN public.productvariants v USING (productid);

\if :commit_import
  COMMIT;
  \echo 'Import committed.'
\else
  ROLLBACK;
  \echo 'Preview complete. No changes were saved (commit_import=false).'
\endif
