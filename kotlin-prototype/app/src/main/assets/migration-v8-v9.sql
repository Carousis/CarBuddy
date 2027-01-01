ALTER TABLE vehicles ADD COLUMN fuel_tank_capacity_ml INTEGER CHECK (fuel_tank_capacity_ml BETWEEN 1000 AND 1000000);
ALTER TABLE fuel_records ADD COLUMN fuel_level_before_percent INTEGER CHECK (fuel_level_before_percent IN (0,25,50,75,100));
ALTER TABLE fuel_records ADD COLUMN filled_full INTEGER NOT NULL DEFAULT 0 CHECK (filled_full IN (0,1));
