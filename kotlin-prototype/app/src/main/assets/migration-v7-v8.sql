ALTER TABLE service_items ADD COLUMN prior_expense_id TEXT REFERENCES manual_expenses(id) ON DELETE RESTRICT;
CREATE INDEX service_item_prior_expense ON service_items(prior_expense_id);
