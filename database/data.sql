-- VulnFollowUp initial data (generated from data/*.json, synthetic records only).
-- Test users are NOT inserted here: the backend creates them at first start with BCrypt hashes
-- (passwords come from configuration, never from the repository). See DataInitializer.

INSERT INTO asset (name, type, owner, environment, active) VALUES
  ('Payments API', 'API', 'analyst', 'PRODUCTION', TRUE),
  ('Application Server', 'SERVER', 'analyst', 'PRODUCTION', TRUE),
  ('Core Database', 'DATABASE', 'admin', 'PRODUCTION', TRUE),
  ('Customer Portal', 'WEB_APP', 'analyst', 'STAGING', TRUE);

INSERT INTO vulnerability (identifier, title, description, reported_at, cvss_version, cvss_vector, cvss_score, severity, status, version) VALUES
  ('VFU-0001', 'Remote code execution in payment gateway library', 'Synthetic record for demonstration purposes only.', CURRENT_DATE, '3.1', 'CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:U/C:H/I:H/A:H', 9.8, 'CRITICAL', 'OPEN', 0),
  ('VFU-0002', 'Information disclosure in error pages', 'Synthetic record for demonstration purposes only.', CURRENT_DATE, '3.1', 'CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:U/C:L/I:N/A:N', 5.3, 'MEDIUM', 'PENDING_REMEDIATION', 0),
  ('VFU-0003', 'Privilege escalation in database role mapping', 'Synthetic record for demonstration purposes only.', CURRENT_DATE, '3.1', 'CVSS:3.1/AV:N/AC:L/PR:L/UI:N/S:U/C:H/I:H/A:H', 8.8, 'HIGH', 'OPEN', 0),
  ('VFU-0004', 'Reflected cross-site scripting in search form', 'Synthetic record for demonstration purposes only.', CURRENT_DATE, '3.1', 'CVSS:3.1/AV:N/AC:L/PR:N/UI:R/S:C/C:L/I:L/A:N', 6.1, 'MEDIUM', 'OPEN', 0),
  ('VFU-0005', 'Weak TLS configuration on internal endpoint', 'Synthetic record for demonstration purposes only.', CURRENT_DATE, '3.1', 'CVSS:3.1/AV:N/AC:H/PR:N/UI:N/S:U/C:H/I:N/A:N', 5.9, 'MEDIUM', 'OPEN', 0),
  ('VFU-0006', 'SQL injection in transaction search', 'Synthetic record for demonstration purposes only.', CURRENT_DATE, '3.1', 'CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:U/C:H/I:H/A:N', 9.1, 'CRITICAL', 'PENDING_REMEDIATION', 0),
  ('VFU-0007', 'Missing rate limiting on login endpoint', 'Synthetic record for demonstration purposes only.', CURRENT_DATE, '3.1', 'CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:U/C:N/I:L/A:L', 6.5, 'MEDIUM', 'OPEN', 0),
  ('VFU-0008', 'Outdated OS package with local privilege escalation', 'Synthetic record for demonstration purposes only.', CURRENT_DATE, '3.1', 'CVSS:3.1/AV:L/AC:L/PR:L/UI:N/S:U/C:H/I:H/A:H', 7.8, 'HIGH', 'OPEN', 0),
  ('VFU-0009', 'Default credentials on admin console', 'Synthetic record for demonstration purposes only.', CURRENT_DATE, '3.1', 'CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:U/C:H/I:H/A:H', 9.8, 'CRITICAL', 'OPEN', 0),
  ('VFU-0010', 'Unencrypted backups of customer data', 'Synthetic record for demonstration purposes only.', CURRENT_DATE, '3.1', 'CVSS:3.1/AV:L/AC:L/PR:L/UI:N/S:U/C:H/I:N/A:N', 5.5, 'MEDIUM', 'PENDING_REMEDIATION', 0),
  ('VFU-0011', 'Server-side request forgery in webhook feature', 'Synthetic record for demonstration purposes only.', CURRENT_DATE, '3.1', 'CVSS:3.1/AV:N/AC:L/PR:L/UI:N/S:C/C:H/I:L/A:N', 8.5, 'HIGH', 'OPEN', 0),
  ('VFU-0012', 'Verbose logging of session identifiers', 'Synthetic record for demonstration purposes only.', CURRENT_DATE, '3.1', 'CVSS:3.1/AV:L/AC:L/PR:L/UI:N/S:U/C:L/I:N/A:N', 3.3, 'LOW', 'OPEN', 0),
  ('VFU-0013', 'Insecure direct object reference in statements API', 'Synthetic record for demonstration purposes only.', CURRENT_DATE, '4.0', 'CVSS:4.0/AV:N/AC:L/AT:N/PR:L/UI:N/VC:H/VI:L/VA:N/SC:N/SI:N/SA:N', 7.1, 'HIGH', 'OPEN', 0),
  ('VFU-0014', 'Missing HTTP security headers', 'Synthetic record for demonstration purposes only.', CURRENT_DATE, '4.0', 'CVSS:4.0/AV:N/AC:L/AT:N/PR:N/UI:N/VC:L/VI:N/VA:N/SC:N/SI:N/SA:N', 6.9, 'MEDIUM', 'PENDING_REMEDIATION', 0),
  ('VFU-0015', 'Denial of service through unbounded upload size', 'Synthetic record for demonstration purposes only.', CURRENT_DATE, '4.0', 'CVSS:4.0/AV:N/AC:L/AT:N/PR:N/UI:N/VC:N/VI:N/VA:H/SC:N/SI:N/SA:N', 8.7, 'HIGH', 'OPEN', 0),
  ('VFU-0016', 'Hardcoded API key in client bundle', 'Synthetic record for demonstration purposes only.', CURRENT_DATE, '4.0', 'CVSS:4.0/AV:N/AC:L/AT:N/PR:N/UI:N/VC:H/VI:N/VA:N/SC:N/SI:N/SA:N', 8.7, 'HIGH', 'OPEN', 0),
  ('VFU-0017', 'Database port exposed to the corporate network', 'Synthetic record for demonstration purposes only.', CURRENT_DATE, '3.1', 'CVSS:3.1/AV:A/AC:L/PR:N/UI:N/S:U/C:H/I:H/A:H', 8.8, 'HIGH', 'OPEN', 0),
  ('VFU-0018', 'Expired internal certificate authority', 'Synthetic record for demonstration purposes only.', CURRENT_DATE, '3.1', 'CVSS:3.1/AV:N/AC:H/PR:N/UI:R/S:U/C:L/I:L/A:N', 3.1, 'LOW', 'PENDING_REMEDIATION', 0),
  ('VFU-0019', 'Stored cross-site scripting in comments', 'Synthetic record for demonstration purposes only.', CURRENT_DATE, '3.1', 'CVSS:3.1/AV:N/AC:L/PR:L/UI:R/S:C/C:L/I:L/A:N', 5.4, 'MEDIUM', 'OPEN', 0),
  ('VFU-0020', 'Deserialization of untrusted data in queue consumer', 'Synthetic record for demonstration purposes only.', CURRENT_DATE, '3.1', 'CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:U/C:H/I:H/A:H', 9.8, 'CRITICAL', 'OPEN', 0),
  ('VFU-0021', 'Directory listing enabled on static assets', 'Synthetic record for demonstration purposes only.', CURRENT_DATE, '3.1', 'CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:U/C:L/I:N/A:N', 5.3, 'MEDIUM', 'OPEN', 0),
  ('VFU-0022', 'Weak password policy for service accounts', 'Synthetic record for demonstration purposes only.', CURRENT_DATE, '3.1', 'CVSS:3.1/AV:N/AC:L/PR:L/UI:N/S:U/C:L/I:L/A:N', 5.4, 'MEDIUM', 'PENDING_REMEDIATION', 0);

INSERT INTO vulnerability_asset (vulnerability_id, asset_id)
SELECT v.id, a.id FROM (VALUES
  ('VFU-0001', 'Payments API'),
  ('VFU-0002', 'Application Server'),
  ('VFU-0003', 'Core Database'),
  ('VFU-0004', 'Customer Portal'),
  ('VFU-0005', 'Payments API'),
  ('VFU-0005', 'Application Server'),
  ('VFU-0006', 'Payments API'),
  ('VFU-0006', 'Core Database'),
  ('VFU-0007', 'Customer Portal'),
  ('VFU-0008', 'Application Server'),
  ('VFU-0009', 'Application Server'),
  ('VFU-0010', 'Core Database'),
  ('VFU-0011', 'Payments API'),
  ('VFU-0012', 'Application Server'),
  ('VFU-0012', 'Customer Portal'),
  ('VFU-0013', 'Payments API'),
  ('VFU-0014', 'Customer Portal'),
  ('VFU-0015', 'Customer Portal'),
  ('VFU-0016', 'Customer Portal'),
  ('VFU-0016', 'Payments API'),
  ('VFU-0017', 'Core Database'),
  ('VFU-0018', 'Application Server'),
  ('VFU-0019', 'Customer Portal'),
  ('VFU-0020', 'Payments API'),
  ('VFU-0020', 'Application Server'),
  ('VFU-0021', 'Application Server'),
  ('VFU-0022', 'Core Database'),
  ('VFU-0022', 'Application Server')
) AS m(identifier, asset_name)
JOIN vulnerability v ON v.identifier = m.identifier
JOIN asset a ON a.name = m.asset_name;
