CREATE TABLE expense_categories (id TEXT NOT NULL PRIMARY KEY, name TEXT NOT NULL COLLATE NOCASE UNIQUE CHECK(length(trim(name))>0), builtin INTEGER NOT NULL DEFAULT 0 CHECK(builtin IN (0,1)));
CREATE TABLE manual_expenses (id TEXT NOT NULL PRIMARY KEY, vehicle_id TEXT NOT NULL REFERENCES vehicles(id), date TEXT NOT NULL, category_id TEXT NOT NULL REFERENCES expense_categories(id), description TEXT NOT NULL CHECK(length(trim(description))>0), amount_idr INTEGER NOT NULL CHECK(typeof(amount_idr)='integer' AND amount_idr>=0), notes TEXT, created_at INTEGER NOT NULL, updated_at INTEGER NOT NULL);
CREATE INDEX manual_expense_vehicle_date ON manual_expenses(vehicle_id,date,created_at,id);
CREATE INDEX manual_expense_category ON manual_expenses(category_id);
INSERT INTO expense_categories(id,name,builtin) VALUES ('parking','Parking',1),('toll','Toll',1),('wash','Car Wash',1),('parts','Spare Parts',1),('accessories','Accessories',1),('insurance','Insurance',1),('other','Other',1);
