ALTER TABLE service_items RENAME TO service_items_v4;
CREATE TABLE IF NOT EXISTS "service_items" ("id" TEXT NOT NULL, "service_record_id" TEXT NOT NULL REFERENCES service_records (id) ON DELETE CASCADE, "name" TEXT NOT NULL, "category" TEXT NOT NULL, "quantity_milli" INTEGER NOT NULL DEFAULT 1000, "unit_price" INTEGER NULL, "brand" TEXT NULL, "part_number" TEXT NULL, "supplier" TEXT NULL, "spare_part_id" TEXT NULL REFERENCES spare_parts (id) ON DELETE SET NULL, "notes" TEXT NULL, PRIMARY KEY ("id"), CHECK (length(trim(name)) > 0), CHECK (category IN ('parts', 'labor', 'package', 'other')), CHECK (quantity_milli > 0 AND unit_price >= 0));
INSERT INTO service_items SELECT * FROM service_items_v4;
DROP TABLE service_items_v4;
CREATE INDEX service_item_record ON service_items (service_record_id);
