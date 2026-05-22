USE bedmaster_dev;

-- ============================================================
-- 1 FACILITY
-- ============================================================
INSERT INTO Facility (name, campus, status) VALUES
('City General Hospital', 'Main Campus', 'ACTIVE');

SET @facilityId = LAST_INSERT_ID();

-- ============================================================
-- 6 UNITS
-- ============================================================
INSERT INTO Unit (facilityid, name, specialty, capacity, status) VALUES
(@facilityId, 'ICU',            'ICU',       100, 'ACTIVE'),
(@facilityId, 'General Ward',   'MED_SURG',  100, 'ACTIVE'),
(@facilityId, 'Cardiac Care',   'MED_SURG',  100, 'ACTIVE'),
(@facilityId, 'Orthopedics',    'MED_SURG',  100, 'ACTIVE'),
(@facilityId, 'Pediatrics',     'PEDS',      100, 'ACTIVE'),
(@facilityId, 'Step-Down Unit', 'STEP_DOWN', 100, 'ACTIVE');

SET @u1 = (SELECT unitid FROM Unit WHERE name = 'ICU'            AND facilityid = @facilityId);
SET @u2 = (SELECT unitid FROM Unit WHERE name = 'General Ward'   AND facilityid = @facilityId);
SET @u3 = (SELECT unitid FROM Unit WHERE name = 'Cardiac Care'   AND facilityid = @facilityId);
SET @u4 = (SELECT unitid FROM Unit WHERE name = 'Orthopedics'    AND facilityid = @facilityId);
SET @u5 = (SELECT unitid FROM Unit WHERE name = 'Pediatrics'     AND facilityid = @facilityId);
SET @u6 = (SELECT unitid FROM Unit WHERE name = 'Step-Down Unit' AND facilityid = @facilityId);

-- ============================================================
-- 10 ROOMS PER UNIT  (60 rooms total)
-- gender values: ANY, MALE, FEMALE
-- ============================================================

INSERT INTO Room (unitid, room_number, gender, status) VALUES
(@u1,'ICU-101','ANY',   'AVAILABLE'), (@u1,'ICU-102','ANY',   'AVAILABLE'),
(@u1,'ICU-103','MALE',  'AVAILABLE'), (@u1,'ICU-104','MALE',  'AVAILABLE'),
(@u1,'ICU-105','FEMALE','AVAILABLE'), (@u1,'ICU-106','FEMALE','AVAILABLE'),
(@u1,'ICU-107','ANY',   'AVAILABLE'), (@u1,'ICU-108','ANY',   'AVAILABLE'),
(@u1,'ICU-109','ANY',   'AVAILABLE'), (@u1,'ICU-110','ANY',   'AVAILABLE');

INSERT INTO Room (unitid, room_number, gender, status) VALUES
(@u2,'GW-101','ANY',   'AVAILABLE'), (@u2,'GW-102','ANY',   'AVAILABLE'),
(@u2,'GW-103','MALE',  'AVAILABLE'), (@u2,'GW-104','MALE',  'AVAILABLE'),
(@u2,'GW-105','FEMALE','AVAILABLE'), (@u2,'GW-106','FEMALE','AVAILABLE'),
(@u2,'GW-107','ANY',   'AVAILABLE'), (@u2,'GW-108','ANY',   'AVAILABLE'),
(@u2,'GW-109','ANY',   'AVAILABLE'), (@u2,'GW-110','ANY',   'AVAILABLE');

INSERT INTO Room (unitid, room_number, gender, status) VALUES
(@u3,'CC-101','ANY',   'AVAILABLE'), (@u3,'CC-102','ANY',   'AVAILABLE'),
(@u3,'CC-103','MALE',  'AVAILABLE'), (@u3,'CC-104','MALE',  'AVAILABLE'),
(@u3,'CC-105','FEMALE','AVAILABLE'), (@u3,'CC-106','FEMALE','AVAILABLE'),
(@u3,'CC-107','ANY',   'AVAILABLE'), (@u3,'CC-108','ANY',   'AVAILABLE'),
(@u3,'CC-109','ANY',   'AVAILABLE'), (@u3,'CC-110','ANY',   'AVAILABLE');

INSERT INTO Room (unitid, room_number, gender, status) VALUES
(@u4,'OR-101','ANY',   'AVAILABLE'), (@u4,'OR-102','ANY',   'AVAILABLE'),
(@u4,'OR-103','MALE',  'AVAILABLE'), (@u4,'OR-104','MALE',  'AVAILABLE'),
(@u4,'OR-105','FEMALE','AVAILABLE'), (@u4,'OR-106','FEMALE','AVAILABLE'),
(@u4,'OR-107','ANY',   'AVAILABLE'), (@u4,'OR-108','ANY',   'AVAILABLE'),
(@u4,'OR-109','ANY',   'AVAILABLE'), (@u4,'OR-110','ANY',   'AVAILABLE');

INSERT INTO Room (unitid, room_number, gender, status) VALUES
(@u5,'PD-101','ANY',   'AVAILABLE'), (@u5,'PD-102','ANY',   'AVAILABLE'),
(@u5,'PD-103','MALE',  'AVAILABLE'), (@u5,'PD-104','MALE',  'AVAILABLE'),
(@u5,'PD-105','FEMALE','AVAILABLE'), (@u5,'PD-106','FEMALE','AVAILABLE'),
(@u5,'PD-107','ANY',   'AVAILABLE'), (@u5,'PD-108','ANY',   'AVAILABLE'),
(@u5,'PD-109','ANY',   'AVAILABLE'), (@u5,'PD-110','ANY',   'AVAILABLE');

INSERT INTO Room (unitid, room_number, gender, status) VALUES
(@u6,'SD-101','ANY',   'AVAILABLE'), (@u6,'SD-102','ANY',   'AVAILABLE'),
(@u6,'SD-103','MALE',  'AVAILABLE'), (@u6,'SD-104','MALE',  'AVAILABLE'),
(@u6,'SD-105','FEMALE','AVAILABLE'), (@u6,'SD-106','FEMALE','AVAILABLE'),
(@u6,'SD-107','ANY',   'AVAILABLE'), (@u6,'SD-108','ANY',   'AVAILABLE'),
(@u6,'SD-109','ANY',   'AVAILABLE'), (@u6,'SD-110','ANY',   'AVAILABLE');

-- ============================================================
-- 10 BEDS PER ROOM  (600 beds total)
-- bed_type values: ICU, STANDARD, ISOLATION_CAPABLE, TELEMETRY, PEDS, LDR
-- ============================================================
INSERT INTO bed (roomid, bed_number, bed_type, status, attributes_json)
SELECT
    r.roomid,
    CONCAT(r.room_number, '-B', LPAD(n.n, 2, '0')) AS bed_number,
    CASE n.n
        WHEN 1  THEN 'ICU'
        WHEN 2  THEN 'STANDARD'
        WHEN 3  THEN 'ISOLATION_CAPABLE'
        WHEN 4  THEN 'STANDARD'
        WHEN 5  THEN 'TELEMETRY'
        WHEN 6  THEN 'ICU'
        WHEN 7  THEN 'STANDARD'
        WHEN 8  THEN 'ISOLATION_CAPABLE'
        WHEN 9  THEN 'STANDARD'
        WHEN 10 THEN 'TELEMETRY'
    END AS bed_type,
    'AVAILABLE' AS status,
    CASE n.n
        WHEN 1  THEN '{"telemetry":true,"oxygen":true,"bariatric":false}'
        WHEN 3  THEN '{"negativePressure":true,"telemetry":true}'
        WHEN 5  THEN '{"telemetry":true,"oxygen":false}'
        WHEN 6  THEN '{"telemetry":true,"oxygen":true,"bariatric":false}'
        WHEN 8  THEN '{"negativePressure":true,"telemetry":true}'
        WHEN 10 THEN '{"telemetry":true,"oxygen":false}'
        ELSE '{"telemetry":false,"oxygen":false}'
    END AS attributes_json
FROM Room r
JOIN (
    SELECT 1 AS n UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5
    UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10
) n ON 1=1
WHERE r.unitid IN (@u1, @u2, @u3, @u4, @u5, @u6);

-- ============================================================
-- VERIFY
-- ============================================================
SELECT 'Facilities' AS entity, COUNT(*) AS total FROM Facility WHERE facilityid = @facilityId
UNION ALL
SELECT 'Units',  COUNT(*) FROM Unit  WHERE facilityid = @facilityId
UNION ALL
SELECT 'Rooms',  COUNT(*) FROM Room  WHERE unitid IN (@u1,@u2,@u3,@u4,@u5,@u6)
UNION ALL
SELECT 'Beds',   COUNT(*) FROM bed   WHERE roomid IN (SELECT roomid FROM Room WHERE unitid IN (@u1,@u2,@u3,@u4,@u5,@u6));
