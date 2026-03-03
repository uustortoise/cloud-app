ALTER TABLE h_device_group ADD COLUMN `config` text DEFAULT NULL;
ALTER TABLE h_device_group ADD COLUMN `update_date` datetime DEFAULT current_timestamp() ON UPDATE current_timestamp();