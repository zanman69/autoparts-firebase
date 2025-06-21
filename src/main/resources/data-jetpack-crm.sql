-- Create wp_zbs_contacts table with correct column prefixes
CREATE TABLE IF NOT EXISTS `wp_zbs_contacts` (
  `ID` bigint(20) NOT NULL AUTO_INCREMENT,
  `zbs_site` int(11) DEFAULT 1,
  `zbs_team` int(11) DEFAULT 0,
  `zbs_owner` int(11) NOT NULL DEFAULT -1,
  `zbsc_created` int(14) NOT NULL,
  `zbsc_lastupdated` int(14) NOT NULL,
  `zbsc_status` varchar(50) NOT NULL DEFAULT '',
  `zbsc_email` varchar(200) NOT NULL DEFAULT '',
  `zbsc_prefix` varchar(20) NOT NULL DEFAULT '',
  `zbsc_fname` varchar(100) NOT NULL DEFAULT '',
  `zbsc_lname` varchar(100) NOT NULL DEFAULT '',
  `zbsc_addr1` varchar(200) NOT NULL DEFAULT '',
  `zbsc_addr2` varchar(200) NOT NULL DEFAULT '',
  `zbsc_city` varchar(100) NOT NULL DEFAULT '',
  `zbsc_county` varchar(100) NOT NULL DEFAULT '',
  `zbsc_country` varchar(100) NOT NULL DEFAULT '',
  `zbsc_postcode` varchar(20) NOT NULL DEFAULT '',
  `zbsc_mobtel` varchar(50) NOT NULL DEFAULT '',
  `zbsc_worktel` varchar(50) NOT NULL DEFAULT '',
  `zbsc_hometel` varchar(50) NOT NULL DEFAULT '',
  PRIMARY KEY (`ID`),
  KEY `zbsc_email` (`zbsc_email`(191)),
  KEY `zbsc_status` (`zbsc_status`),
  KEY `zbsc_created` (`zbsc_created`),
  KEY `zbsc_lastupdated` (`zbsc_lastupdated`),
  KEY `zbs_site` (`zbs_site`),
  KEY `zbs_team` (`zbs_team`),
  KEY `zbs_owner` (`zbs_owner`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Insert test customer
INSERT INTO `wp_zbs_contacts` (
  `zbs_site`, `zbs_team`, `zbs_owner`, `zbsc_created`, `zbsc_lastupdated`, 
  `zbsc_status`, `zbsc_email`, `zbsc_fname`, `zbsc_lname`, 
  `zbsc_addr1`, `zbsc_city`, `zbsc_country`, `zbsc_postcode`,
  `zbsc_worktel`, `zbsc_mobtel`
) VALUES (
  1, 1, -1, 
  UNIX_TIMESTAMP(), 
  UNIX_TIMESTAMP(),
  'Customer', 
  'test.customer@example.com', 
  'John', 
  'Doe',
  '123 Main St', 
  'New York', 
  'US', 
  '10001',
  '+1 (555) 123-4567', 
  '+1 (555) 987-6543'
);
