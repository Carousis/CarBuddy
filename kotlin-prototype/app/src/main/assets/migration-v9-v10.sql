ALTER TABLE app_settings ADD COLUMN date_format TEXT NOT NULL DEFAULT 'dd/MM/yyyy' CHECK(date_format IN ('dd/MM/yyyy','MM/dd/yyyy','yyyy-MM-dd','dd MMM yyyy'));
