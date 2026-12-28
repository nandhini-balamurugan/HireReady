-- =============================================================================
-- HireReady – Seed Data (Development / Demo Environment Only)
-- Demo Passwords (BCrypt cost 10 via Spring Security BCryptPasswordEncoder):
--   Admin     : admin@hireready.edu     / Admin@123
--   Recruiter : recruiter@techcorp.com  / Recruiter@123   (APPROVED)
--   Recruiter : hr@cloudnova.io         / Recruiter@123   (PENDING)
--   Student   : aarav.sharma@college.edu / Student@123
-- =============================================================================

USE hireready_db;

-- 1. Master Skills Catalog
INSERT IGNORE INTO skills (name, canonical_key, category, skill_family, aliases_json) VALUES
('Java', 'java', 'LANGUAGE', 'JVM', '["Java","Core Java","Java 8","Java 17","Java 21"]'),
('Python', 'python', 'LANGUAGE', 'PYTHON', '["Python","Python3","Python 3"]'),
('JavaScript', 'javascript', 'LANGUAGE', 'JS_TS', '["JavaScript","JS","ES6"]'),
('TypeScript', 'typescript', 'LANGUAGE', 'JS_TS', '["TypeScript","TS"]'),
('C++', 'cpp', 'LANGUAGE', 'C_CPP', '["C++","CPP"]'),
('HTML', 'html', 'WEB', 'WEB_CORE', '["HTML","HTML5"]'),
('CSS', 'css', 'WEB', 'WEB_CORE', '["CSS","CSS3"]'),
('Tailwind CSS', 'tailwind-css', 'WEB', 'CSS_FRAMEWORK', '["Tailwind","Tailwind CSS"]'),
('Bootstrap', 'bootstrap', 'WEB', 'CSS_FRAMEWORK', '["Bootstrap","Bootstrap 5"]'),
('React.js', 'react-js', 'FRAMEWORK', 'REACT', '["React","React.js","ReactJS"]'),
('Node.js', 'node-js', 'FRAMEWORK', 'NODE', '["Node","Node.js","NodeJS"]'),
('Spring Boot', 'spring-boot', 'FRAMEWORK', 'SPRING', '["Spring Boot","SpringBoot","Spring"]'),
('Spring Security', 'spring-security', 'FRAMEWORK', 'SPRING', '["Spring Security"]'),
('Hibernate / JPA', 'hibernate-jpa', 'FRAMEWORK', 'SPRING', '["Hibernate","JPA","Spring Data JPA"]'),
('REST APIs', 'rest-api', 'CS_FUNDAMENTAL', 'API', '["REST","REST API","RESTful APIs"]'),
('Microservices', 'microservices', 'CS_FUNDAMENTAL', 'DISTRIBUTED', '["Microservices"]'),
('SQL', 'sql', 'DATABASE', 'SQL', '["SQL","Structured Query Language"]'),
('MySQL', 'mysql', 'DATABASE', 'SQL', '["MySQL","My SQL"]'),
('PostgreSQL', 'postgresql', 'DATABASE', 'SQL', '["PostgreSQL","Postgres"]'),
('MongoDB', 'mongodb', 'DATABASE', 'NOSQL', '["MongoDB","Mongo"]'),
('Redis', 'redis', 'DATABASE', 'NOSQL', '["Redis"]'),
('Data Structures & Algorithms', 'dsa', 'CS_FUNDAMENTAL', 'DSA', '["DSA","Data Structures","Algorithms"]'),
('OOP', 'oop', 'CS_FUNDAMENTAL', 'OOP', '["OOP","OOPs","Object-Oriented Programming"]'),
('DBMS', 'dbms', 'CS_FUNDAMENTAL', 'SQL', '["DBMS","Database Management System"]'),
('Git', 'git', 'TOOL', 'VCS', '["Git","GitHub","GitLab"]'),
('Docker', 'docker', 'CLOUD_DEVOPS', 'CONTAINERS', '["Docker"]'),
('Kubernetes', 'kubernetes', 'CLOUD_DEVOPS', 'CONTAINERS', '["Kubernetes","K8s"]'),
('AWS', 'aws', 'CLOUD_DEVOPS', 'CLOUD', '["AWS","Amazon Web Services"]'),
('JUnit', 'junit', 'TOOL', 'TESTING', '["JUnit","Mockito"]'),
('Maven', 'maven', 'TOOL', 'BUILD', '["Maven"]'),
('Postman', 'postman', 'TOOL', 'API', '["Postman"]'),
('Machine Learning', 'machine-learning', 'AI_ML', 'ML', '["Machine Learning","ML"]'),
('NLP', 'nlp', 'AI_ML', 'ML', '["NLP","Natural Language Processing"]');

-- 2. Users
INSERT IGNORE INTO users (id, full_name, email, password_hash, role, is_active) VALUES
(1, 'Placement Admin', 'admin@hireready.edu', '$2a$10$1uC9ofhbvtTuTr6pKoRaD.lHMMUYsfiKDyzMBVURw8Ddm./Bb/Rmu', 'ADMIN', TRUE),
(2, 'Priya Nair', 'recruiter@techcorp.com', '$2a$10$EuE4LkfHybenHzFRVuacw.V82l9mp4RFYlVX.4pKH.JGPaRWeskam', 'RECRUITER', TRUE),
(3, 'Rohan Mehta', 'hr@cloudnova.io', '$2a$10$EuE4LkfHybenHzFRVuacw.V82l9mp4RFYlVX.4pKH.JGPaRWeskam', 'RECRUITER', TRUE),
(4, 'Aarav Sharma', 'aarav.sharma@college.edu', '$2a$10$szT9SbBD59jLHDqyeiInzun.B./6TA4m7R0nc00t39GnfObjB.fre', 'STUDENT', TRUE);

-- 3. Student Profile
INSERT IGNORE INTO student_profiles (id, user_id, roll_number, college_name, degree, branch, graduation_year, cgpa, phone, linkedin_url, github_url, bio, readiness_score) VALUES
(1, 4, 'CS2026-042', 'National Institute of Technology', 'B.Tech', 'CSE', 2026, 8.45, '+91-9876543210',
 'https://linkedin.com/in/aarav-sharma-demo', 'https://github.com/aarav-demo',
 'Final-year CSE student passionate about full-stack Java and React web development.', 62.00);

-- 4. Recruiter Profiles
INSERT IGNORE INTO recruiter_profiles (id, user_id, company_name, company_website, industry, company_size, location, designation, company_description, approval_status, approved_by, approved_at) VALUES
(1, 2, 'TechCorp Solutions', 'https://techcorp.example.com', 'Information Technology', '500-1000', 'Bengaluru, India', 'Senior Technical Recruiter',
 'Enterprise SaaS and cloud engineering company hiring full-stack campus talent.', 'APPROVED', 1, CURRENT_TIMESTAMP),
(2, 3, 'CloudNova Labs', 'https://cloudnova.example.com', 'Cloud & DevOps', '100-500', 'Hyderabad, India', 'Campus Hiring Lead',
 'Cloud-native platform engineering startup building distributed observability tools.', 'PENDING', NULL, NULL);

-- 5. Sample Jobs
INSERT IGNORE INTO jobs (id, recruiter_id, title, description, location, work_mode, job_type, salary_min, salary_max, min_cgpa, eligible_branches, eligible_grad_years, application_deadline, status) VALUES
(1, 1, 'Full Stack Java Developer',
 'Build scalable web applications using Java, Spring Boot, MySQL, React.js, and Microservices architecture.',
 'Bengaluru, India', 'HYBRID', 'FULL_TIME', 700000.00, 1200000.00, 7.00, '["CSE","IT","ECE"]', '[2026,2027]', '2027-06-30', 'OPEN'),
(2, 1, 'Frontend React Developer',
 'Develop responsive SaaS dashboards and reusable UI components with React.js, JavaScript, HTML, CSS, and REST APIs.',
 'Pune, India', 'REMOTE', 'FULL_TIME', 600000.00, 1000000.00, 6.50, '["CSE","IT","ECE","EEE"]', '[2026,2027]', '2027-06-30', 'OPEN'),
(3, 1, 'Backend Platform Intern',
 'Work with our platform team on Python/Java services, SQL performance tuning, Docker, and Git workflows.',
 'Bengaluru, India', 'ONSITE', 'INTERNSHIP', 30000.00, 45000.00, 7.50, '["CSE","IT"]', '[2026,2027]', '2027-05-31', 'OPEN');

-- 6. Job Requirements
-- Job 1: Full Stack Java Developer (Exact spec example: Java, Spring Boot, MySQL, React.js, Microservices)
INSERT IGNORE INTO job_requirements (job_id, skill_id, requirement_type, weight)
SELECT 1, id, 'REQUIRED', 1.00 FROM skills WHERE canonical_key IN ('java','spring-boot','mysql','react-js','microservices');

-- Job 2: Frontend React Developer
INSERT IGNORE INTO job_requirements (job_id, skill_id, requirement_type, weight)
SELECT 2, id, 'REQUIRED', 1.00 FROM skills WHERE canonical_key IN ('html','css','javascript','react-js','git');

-- Job 3: Backend Platform Intern
INSERT IGNORE INTO job_requirements (job_id, skill_id, requirement_type, weight)
SELECT 3, id, 'REQUIRED', 1.00 FROM skills WHERE canonical_key IN ('java','python','sql','docker','git');

-- 7. Curated Interview & Aptitude Question Bank
INSERT IGNORE INTO interview_questions (category, topic, company_name, difficulty, question_text, options_json, correct_option, sample_answer, explanation, source) VALUES
('TECHNICAL', 'Java', NULL, 'MEDIUM',
 'What is the difference between HashMap and ConcurrentHashMap in Java?',
 NULL, NULL,
 'HashMap is not thread-safe and allows one null key and multiple null values. ConcurrentHashMap is thread-safe using fine-grained bucket-level locking/CAS in Java 8+, does not allow null keys or values, and supports safe concurrent iteration.',
 'Prefer ConcurrentHashMap in multi-threaded Spring services instead of Collections.synchronizedMap to avoid coarse global locking.', 'CURATED'),
('TECHNICAL', 'Spring Boot', 'TechCorp Solutions', 'MEDIUM',
 'How does Spring Boot auto-configuration work under the hood?',
 NULL, NULL,
 'Via @EnableAutoConfiguration (included in @SpringBootApplication), Spring Boot loads candidate configuration classes listed in META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports and activates them using @Conditional annotations like @ConditionalOnClass and @ConditionalOnMissingBean.',
 'Understanding @Conditional lets you customize or override default beans cleanly.', 'CURATED'),
('TECHNICAL', 'React.js', NULL, 'EASY',
 'Explain the purpose of the dependency array in React useEffect.',
 NULL, NULL,
 'The dependency array controls when the effect re-runs: omit it to run after every render, pass [] to run only once on mount (and cleanup on unmount), or list values so the effect re-runs whenever any dependency changes.',
 'Missing dependencies can cause stale closures; unstable object/function references can cause infinite loops.', 'CURATED'),
('TECHNICAL', 'SQL', NULL, 'MEDIUM',
 'What is the difference between WHERE and HAVING clauses in SQL?',
 NULL, NULL,
 'WHERE filters individual rows before grouping (cannot reference aggregate functions), while HAVING filters aggregated groups after GROUP BY has been executed.',
 'Push non-aggregate filters into WHERE whenever possible so the database scans fewer rows before grouping.', 'CURATED'),
('TECHNICAL', 'DBMS', NULL, 'MEDIUM',
 'Explain the ACID properties of a database transaction.',
 NULL, NULL,
 'Atomicity (all-or-nothing), Consistency (preserves DB invariants/constraints), Isolation (concurrent transactions do not corrupt each other), Durability (committed data survives crashes).',
 'InnoDB in MySQL implements ACID using undo/redo logs and MVCC.', 'CURATED'),
('TECHNICAL', 'OOP', NULL, 'EASY',
 'Differentiate between method overloading and method overriding in Java.',
 NULL, NULL,
 'Overloading (compile-time polymorphism) defines multiple methods with the same name but different parameter lists in the same class. Overriding (runtime polymorphism) redefines a superclass method with the same signature in a subclass.',
 'Return type alone cannot overload a method; overriding can use a covariant return type.', 'CURATED'),
('TECHNICAL', 'Data Structures', NULL, 'MEDIUM',
 'How would you detect a cycle in a singly linked list in O(1) extra space?',
 NULL, NULL,
 'Use Floyd''s Tortoise and Hare algorithm with two pointers (slow moving 1 step, fast moving 2 steps). If they ever meet, a cycle exists; if fast reaches null, there is no cycle.',
 'Time complexity is O(n) and space complexity is O(1), superior to a HashSet approach.', 'CURATED'),
('TECHNICAL', 'Python', NULL, 'EASY',
 'What is the difference between a list and a tuple in Python?',
 NULL, NULL,
 'Lists are mutable ordered collections defined with [], suitable for dynamic data. Tuples are immutable ordered collections defined with (), faster to iterate, and hashable (usable as dict keys) if all elements are hashable.',
 'Immutability signals fixed records and protects against accidental mutation.', 'CURATED'),
('APTITUDE', 'Quantitative', NULL, 'EASY',
 'A train 150 m long passes a pole in 15 seconds. What is its speed in km/h?',
 '["30 km/h","36 km/h","45 km/h","54 km/h"]', 'B',
 '36 km/h',
 'Speed = 150 m / 15 s = 10 m/s. Multiply by 18/5 to convert to km/h: 10 * 18/5 = 36 km/h.', 'CURATED'),
('LOGICAL_REASONING', 'Number Series', NULL, 'EASY',
 'Find the next number in the series: 2, 6, 12, 20, 30, ?',
 '["36","40","42","48"]', 'C',
 '42',
 'Differences increase by 2 each step: +4, +6, +8, +10, so next is +12 → 30 + 12 = 42 (n*(n+1) for n=1..6).', 'CURATED');

-- 8. Initial Welcome Notification for Admin
INSERT IGNORE INTO notifications (user_id, title, message, type, is_read) VALUES
(1, 'Pending Recruiter Approval', 'CloudNova Labs (Rohan Mehta) has registered and awaits your approval.', 'RECRUITER_APPROVAL', FALSE);
