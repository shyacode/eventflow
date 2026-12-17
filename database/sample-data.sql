-- Sample data. Run after schema.sql on EMPTY tables. Dates are relative to the day you load it.
BEGIN;
INSERT INTO organizers (id,name,email,organization,phone,created_at) VALUES
(1,'Priya Raman','priya@techcircle.org','Tech Circle','+91 98765 43210',now() - INTERVAL '199 days'),
(2,'Arjun Menon','arjun@designguild.in','Design Guild','+91 98400 11223',now() - INTERVAL '198 days'),
(3,'Fathima Noor','fathima@greenfuture.org','Green Future Trust','+91 99620 55667',now() - INTERVAL '197 days'),
(4,'Daniel Joseph','daniel@startuphub.in','Startup Hub','+91 90030 77889',now() - INTERVAL '196 days');
INSERT INTO venues (id,name,location,capacity,description,created_at) VALUES
(1,'Marina Convention Centre','Chennai',500,'Main hall with stage and projection.',now() - INTERVAL '189 days'),
(2,'Innovation Lab','Bengaluru',60,'Hands-on workshop space.',now() - INTERVAL '188 days'),
(3,'Heritage Auditorium','Coimbatore',250,'Tiered seating auditorium.',now() - INTERVAL '187 days'),
(4,'Lakeview Pavilion','Hyderabad',150,'Open-air pavilion.',now() - INTERVAL '186 days');
INSERT INTO attendees (id,name,email,contact,created_at) VALUES
(1,'Aisha Khan','aisha.khan@example.com','9800000001',now() - INTERVAL '179 days'),
(2,'Bharath Kumar','bharath.kumar@example.com','9800000002',now() - INTERVAL '178 days'),
(3,'Chitra Devi','chitra.devi@example.com','9800000003',now() - INTERVAL '177 days'),
(4,'Deepak Raj','deepak.raj@example.com','9800000004',now() - INTERVAL '176 days'),
(5,'Elena Thomas','elena.thomas@example.com','9800000005',now() - INTERVAL '175 days'),
(6,'Farhan Ali','farhan.ali@example.com','9800000006',now() - INTERVAL '174 days'),
(7,'Gayathri S','gayathri.s@example.com','9800000007',now() - INTERVAL '173 days'),
(8,'Harish V','harish.v@example.com','9800000008',now() - INTERVAL '172 days'),
(9,'Indu Prakash','indu.prakash@example.com','9800000009',now() - INTERVAL '171 days'),
(10,'Jeevan Mathew','jeevan.mathew@example.com','9800000010',now() - INTERVAL '170 days'),
(11,'Kavya Nair','kavya.nair@example.com','9800000011',now() - INTERVAL '169 days'),
(12,'Lokesh M','lokesh.m@example.com','9800000012',now() - INTERVAL '168 days');
INSERT INTO events (id,title,description,event_date,category,status,registration_limit,organizer_id,venue_id,created_at,updated_at) VALUES
(1,'AI Frontiers Summit','Talks and demos on applied artificial intelligence.',date_trunc('day',now()) + INTERVAL '18 days 10 hours','Technology','UPCOMING',300,1,1,now() - INTERVAL '114 days',now() - INTERVAL '114 days'),
(2,'React Workshop','A practical day building interfaces with React.',date_trunc('day',now()) + INTERVAL '9 days 10 hours','Workshop','UPCOMING',3,1,2,now() - INTERVAL '108 days',now() - INTERVAL '108 days'),
(3,'Design Systems Meetup','Sharing what works in design systems.',date_trunc('day',now()) + INTERVAL '32 days 10 hours','Design','UPCOMING',80,2,3,now() - INTERVAL '102 days',now() - INTERVAL '102 days'),
(4,'Climate Action Forum','Panels on local climate solutions.',date_trunc('day',now()) + INTERVAL '55 days 10 hours','Environment','UPCOMING',150,3,4,now() - INTERVAL '96 days',now() - INTERVAL '96 days'),
(5,'Founder Pitch Night','Early-stage founders pitch to mentors.',date_trunc('day',now()) + INTERVAL '0 days 10 hours','Business','ONGOING',100,4,1,now() - INTERVAL '90 days',now() - INTERVAL '90 days'),
(6,'Cloud Native Day','Containers, pipelines and observability.',date_trunc('day',now()) + INTERVAL '-35 days 10 hours','Technology','COMPLETED',200,1,3,now() - INTERVAL '84 days',now() - INTERVAL '84 days'),
(7,'UX Research Bootcamp','Interviewing and usability testing basics.',date_trunc('day',now()) + INTERVAL '-70 days 10 hours','Workshop','COMPLETED',40,2,2,now() - INTERVAL '78 days',now() - INTERVAL '78 days'),
(8,'Startup Legal Clinic','Cancelled due to speaker unavailability.',date_trunc('day',now()) + INTERVAL '-10 days 10 hours','Business','CANCELLED',50,4,4,now() - INTERVAL '72 days',now() - INTERVAL '72 days'),
(9,'Data Storytelling Masterclass','Turning analysis into clear narratives.',date_trunc('day',now()) + INTERVAL '75 days 10 hours','Workshop','DRAFT',45,3,2,now() - INTERVAL '66 days',now() - INTERVAL '66 days');
INSERT INTO registrations (id,event_id,attendee_id,registered_at,status) VALUES
(1,1,1,now() - INTERVAL '8 days' - INTERVAL '1 minutes','CONFIRMED'),
(2,1,2,now() - INTERVAL '15 days' - INTERVAL '2 minutes','CONFIRMED'),
(3,1,3,now() - INTERVAL '22 days' - INTERVAL '3 minutes','CONFIRMED'),
(4,1,4,now() - INTERVAL '29 days' - INTERVAL '4 minutes','CONFIRMED'),
(5,1,5,now() - INTERVAL '36 days' - INTERVAL '5 minutes','CONFIRMED'),
(6,1,6,now() - INTERVAL '3 days' - INTERVAL '6 minutes','CONFIRMED'),
(7,1,7,now() - INTERVAL '10 days' - INTERVAL '7 minutes','CONFIRMED'),
(8,1,8,now() - INTERVAL '17 days' - INTERVAL '8 minutes','CONFIRMED'),
(9,1,9,now() - INTERVAL '24 days' - INTERVAL '9 minutes','CANCELLED'),
(10,2,1,now() - INTERVAL '31 days' - INTERVAL '10 minutes','CONFIRMED'),
(11,2,2,now() - INTERVAL '38 days' - INTERVAL '11 minutes','CONFIRMED'),
(12,2,3,now() - INTERVAL '5 days' - INTERVAL '12 minutes','CONFIRMED'),
(13,2,4,now() - INTERVAL '12 days' - INTERVAL '13 minutes','WAITLISTED'),
(14,3,5,now() - INTERVAL '19 days' - INTERVAL '14 minutes','CONFIRMED'),
(15,3,6,now() - INTERVAL '26 days' - INTERVAL '15 minutes','CONFIRMED'),
(16,3,10,now() - INTERVAL '33 days' - INTERVAL '16 minutes','CONFIRMED'),
(17,4,7,now() - INTERVAL '40 days' - INTERVAL '17 minutes','CONFIRMED'),
(18,4,11,now() - INTERVAL '7 days' - INTERVAL '18 minutes','CONFIRMED'),
(19,5,2,now() - INTERVAL '14 days' - INTERVAL '19 minutes','CONFIRMED'),
(20,5,4,now() - INTERVAL '21 days' - INTERVAL '20 minutes','CONFIRMED'),
(21,5,6,now() - INTERVAL '28 days' - INTERVAL '21 minutes','CONFIRMED'),
(22,5,8,now() - INTERVAL '35 days' - INTERVAL '22 minutes','CONFIRMED'),
(23,5,10,now() - INTERVAL '2 days' - INTERVAL '23 minutes','CONFIRMED'),
(24,5,12,now() - INTERVAL '9 days' - INTERVAL '24 minutes','CONFIRMED'),
(25,6,1,now() - INTERVAL '43 days' - INTERVAL '25 minutes','CONFIRMED'),
(26,6,3,now() - INTERVAL '44 days' - INTERVAL '26 minutes','CONFIRMED'),
(27,6,5,now() - INTERVAL '45 days' - INTERVAL '27 minutes','CONFIRMED'),
(28,6,7,now() - INTERVAL '46 days' - INTERVAL '28 minutes','CONFIRMED'),
(29,6,9,now() - INTERVAL '47 days' - INTERVAL '29 minutes','CONFIRMED'),
(30,6,11,now() - INTERVAL '48 days' - INTERVAL '30 minutes','CONFIRMED'),
(31,6,12,now() - INTERVAL '49 days' - INTERVAL '31 minutes','CONFIRMED'),
(32,7,2,now() - INTERVAL '85 days' - INTERVAL '32 minutes','CONFIRMED'),
(33,7,3,now() - INTERVAL '86 days' - INTERVAL '33 minutes','CONFIRMED'),
(34,7,4,now() - INTERVAL '87 days' - INTERVAL '34 minutes','CANCELLED'),
(35,8,5,now() - INTERVAL '28 days' - INTERVAL '35 minutes','CANCELLED');
SELECT setval(pg_get_serial_sequence('organizers','id'), (SELECT max(id) FROM organizers));
SELECT setval(pg_get_serial_sequence('venues','id'), (SELECT max(id) FROM venues));
SELECT setval(pg_get_serial_sequence('attendees','id'), (SELECT max(id) FROM attendees));
SELECT setval(pg_get_serial_sequence('events','id'), (SELECT max(id) FROM events));
SELECT setval(pg_get_serial_sequence('registrations','id'), (SELECT max(id) FROM registrations));
COMMIT;
