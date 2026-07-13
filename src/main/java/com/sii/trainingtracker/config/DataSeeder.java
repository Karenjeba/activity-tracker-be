package com.sii.trainingtracker.config;

import com.sii.trainingtracker.model.*;
import com.sii.trainingtracker.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.*;

import static com.sii.trainingtracker.model.Training.Category.*;

@Profile("dev")
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final TrainingRepository   trainingRepository;
    private final EmployeeRepository   employeeRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final TimesheetRepository  timesheetRepository;
    private final ProjectRepository    projectRepository;
    private final SprintRepository     sprintRepository;
    private final TeamRepository       teamRepository;

    public DataSeeder(TrainingRepository trainingRepository,
                      EmployeeRepository employeeRepository,
                      EnrollmentRepository enrollmentRepository,
                      TimesheetRepository timesheetRepository,
                      ProjectRepository projectRepository,
                      SprintRepository sprintRepository,
                      TeamRepository teamRepository) {
        this.trainingRepository   = trainingRepository;
        this.employeeRepository   = employeeRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.timesheetRepository  = timesheetRepository;
        this.projectRepository    = projectRepository;
        this.sprintRepository     = sprintRepository;
        this.teamRepository       = teamRepository;
    }

    // -----------------------------------------------------------------------
    // Main entry point
    // -----------------------------------------------------------------------
    @Override
    public void run(String... args) {
        log.info("Starting data seeding (dev profile)");

        // ======================================================================
        // TEAMS
        // ======================================================================
        ensureTeam("Airbus-IT", "Airbus IT");
        ensureTeam("Airbus-CS", "Airbus-CS");
        ensureTeam("Thales", "Thales");

        log.info("Teams ensured: {}", teamRepository.count());

        // ======================================================================
        // EMPLOYEES — organised by team / role hierarchy
        //
        //   Airbus-IT ── Tech Lead : Arjun Mehta
        //                 Members  : Priya Sharma, Vikram Nair
        //
        //   Airbus-CS ── Tech Lead : Deepa Krishnan
        //                 Members  : Rahul Patel, Meera Iyer
        //
        //   Thales    ── Tech Lead : Sneha Reddy
        //                 Members  : Fatima Khan, Rohan Das
        // ======================================================================

        // ── Airbus-IT ──
        Employee karen  = ensureEmployee("Karen Jebakany",    "karen@sii.com",    "Technical Lead",   "Airbus-IT", "TECH_LEAD");
        Employee priya  = ensureEmployee("Priya Aggarwal",   "priya.aggarwal@sii.com",   "Senior Software Engineer",  "Airbus-IT", "EMPLOYEE");
        Employee sowmya = ensureEmployee("Sowmya Subramanya",    "sowmya@sii.com",    "Senior Software Developer", "Airbus-IT", "EMPLOYEE");

        // ── Airbus-CS ──
        Employee deepa  = ensureEmployee("Deepa Krishnan", "deepa.krishnan@sii.com", "System Architect",   "Airbus-CS", "TECH_LEAD");
        Employee rahul  = ensureEmployee("Rahul Patel",    "rahul.patel@sii.com",    "Backend Developer",  "Airbus-CS", "EMPLOYEE");
        Employee meera  = ensureEmployee("Meera Iyer",     "meera.iyer@sii.com",     "QA Lead",            "Airbus-CS", "EMPLOYEE");

        // ── Thales ──
        Employee sneha  = ensureEmployee("Sneha Reddy",    "sneha.reddy@sii.com",    "Team Lead",          "Thales",    "TECH_LEAD");
        Employee fatima = ensureEmployee("Fatima Khan",    "fatima.khan@sii.com",    "QA Engineer",        "Thales",    "EMPLOYEE");
        Employee rohan  = ensureEmployee("Rohan Das",      "rohan.das@sii.com",      "DevOps Engineer",    "Thales",    "EMPLOYEE");

        log.info("Employees ensured: {}", employeeRepository.count());

        // --- Backward-compat migration: patch employees that pre-date the team field ---
        Map<String, String> teamByEmail = new HashMap<>();
        teamByEmail.put("karen@sii.com",    "Airbus-IT");
        teamByEmail.put("priya.aggarwal@sii.com",   "Airbus-IT");
        teamByEmail.put("sowmya@sii.com",    "Airbus-IT");
        teamByEmail.put("deepa.krishnan@sii.com", "Airbus-CS");
        teamByEmail.put("rahul.patel@sii.com",    "Airbus-CS");
        teamByEmail.put("meera.iyer@sii.com",     "Airbus-CS");
        teamByEmail.put("sneha.reddy@sii.com",    "Thales");
        teamByEmail.put("fatima.khan@sii.com",    "Thales");
        teamByEmail.put("rohan.das@sii.com",      "Thales");

        employeeRepository.findAll().stream()
                .filter(emp -> emp.team() == null)
                .forEach(emp -> {
                    String team = teamByEmail.get(emp.email());
                    if (team != null)
                        employeeRepository.save(
                                new Employee(emp.id(), emp.name(), emp.email(), emp.role(), team, emp.systemRole()));
                });

        // ======================================================================
        // TRAINING CATALOG + ENROLLMENTS (first-run only)
        // ======================================================================
        if (trainingRepository.count() == 0) {
            log.info("Seeding training catalog and enrollments...");
            List<Training> catalog = List.of(
                    t("Docker Onboarding", "https://360learning.siinergy.net/course/play/64ba7e0bfe3ad9a87c2a2488", TECHNICAL),
                    t("GitLab Onboarding", "https://360learning.siinergy.net/course/play/64c7b9c55192fca46d53fdf3", TECHNICAL),
                    t("Software", "https://360learning.siinergy.net/course/play/65ba06369ff4c4e80403b48d", TECHNICAL),
                    t("Infrastructures & Cloud", "https://360learning.siinergy.net/course/play/65ba0ab11b7dca0de4f7b972", TECHNICAL),
                    t("Data & Artificial Intelligence", "https://360learning.siinergy.net/course/play/65ba1a8ef354b05524479e5d", TECHNICAL),
                    t("Testing", "https://360learning.siinergy.net/course/play/65ba2122938940b20491c96f", TECHNICAL),
                    t("Cybersecurity", "https://360learning.siinergy.net/course/play/65ba29e094684d84a243fdad", TECHNICAL),
                    t("3rd Party Software", "https://360learning.siinergy.net/course/play/6662bde0fca30eac269a9f5d", TECHNICAL),
                    t("Sensibilisation Agile - Scrum Master", "https://360learning.siinergy.net/course/play/667020a594735d5030461281", TECHNICAL),

                    t("Introduction to Scrum", "https://360learning.siinergy.net/course/play/64787ee655e68d2cc84152b1", SOFT_SKILLS),
                    t("Communication, Planning, Conflict Management", "https://360learning.siinergy.net/course/play/652eb75bf0951c4e538077e1", SOFT_SKILLS),
                    t("Preparing Candidate Interview", "https://360learning.siinergy.net/course/play/646cb2ae614108af7d1f30e5", SOFT_SKILLS),
                    t("Evaluate Your Candidate", "https://360learning.siinergy.net/course/play/646cb45e83bcfd2560fc432f", SOFT_SKILLS),
                    t("Closing a Candidate", "https://360learning.siinergy.net/course/play/646cc2d2497504b3cd94e8ea", SOFT_SKILLS),
                    t("Leadership & Team Management", "https://360learning.siinergy.net/course/play/652eaeef380801cb8b7713f3", SOFT_SKILLS),

                    t("Document Management", "https://360learning.siinergy.net/course/play/636ba5e2464a9b219787143f", PROJECT_MANAGEMENT),
                    t("Action Management", "https://360learning.siinergy.net/course/play/637c9cde737d7d76d0fa6493", PROJECT_MANAGEMENT),
                    t("Requirement management", "https://360learning.siinergy.net/course/play/638a216cbaeadf3b1a517c28", PROJECT_MANAGEMENT),
                    t("IStep and Flexshore Management", "https://360learning.siinergy.net/course/play/63974f26a4f855a1ff080638", PROJECT_MANAGEMENT),
                    t("Breakdown Structure Management", "https://360learning.siinergy.net/course/play/639c92896c91d2b27c832a5b", PROJECT_MANAGEMENT),
                    t("Project Financial Management", "https://360learning.siinergy.net/course/play/63ab10dee0b03f43f0f73ce4", PROJECT_MANAGEMENT),
                    t("Configuration Management", "https://360learning.siinergy.net/course/play/63bed3c1c9446a50b1f19969", PROJECT_MANAGEMENT),
                    t("Resources and Skills Management", "https://360learning.siinergy.net/course/play/63d28c16dbed6b3bcabb59ba", PROJECT_MANAGEMENT),
                    t("Capacity Management", "https://360learning.siinergy.net/course/play/63d7a54ddcac2c41f4f5dd67", PROJECT_MANAGEMENT),
                    t("Project Schedule and Workload Management", "https://360learning.siinergy.net/course/play/63da6ce975a539bf8a1518d2", PROJECT_MANAGEMENT),
                    t("Work Unit Management", "https://360learning.siinergy.net/course/play/63e4f139ab6759068ae7673b", PROJECT_MANAGEMENT),
                    t("Risks And Opportunities Management", "https://360learning.siinergy.net/course/play/63efb27fc6ca4410d7396f01", PROJECT_MANAGEMENT),
                    t("Subcontracting Management", "https://360learning.siinergy.net/course/play/63f62575b72840ee0ac6c234", PROJECT_MANAGEMENT)
            );
            List<Training> saved = trainingRepository.saveAll(catalog);

            Training docker     = byHeading(saved, "Docker Onboarding");
            Training gitlab     = byHeading(saved, "GitLab Onboarding");
            Training scrum      = byHeading(saved, "Introduction to Scrum");
            Training leadership = byHeading(saved, "Leadership & Team Management");
            Training cyber      = byHeading(saved, "Cybersecurity");
            Training testing    = byHeading(saved, "Testing");
            Training comms      = byHeading(saved, "Communication, Planning, Conflict Management");

            enroll(priya,  docker,     Enrollment.Status.COMPLETED,   "2026-04-10", "2026-04-12");
            enroll(priya,  gitlab,     Enrollment.Status.IN_PROGRESS, "2026-05-01", null);
            enroll(priya,  scrum,      Enrollment.Status.ENROLLED,    "2026-06-10", null);
            enroll(karen,  leadership, Enrollment.Status.COMPLETED,   "2026-03-01", "2026-03-05");
            enroll(karen,  cyber,      Enrollment.Status.COMPLETED,   "2026-04-15", "2026-04-16");
            enroll(karen,  testing,    Enrollment.Status.IN_PROGRESS, "2026-06-01", null);
            enroll(fatima, testing,    Enrollment.Status.COMPLETED,   "2026-02-20", "2026-02-22");
            enroll(fatima, comms,      Enrollment.Status.ENROLLED,    "2026-06-15", null);
            enroll(rohan,  docker,     Enrollment.Status.COMPLETED,   "2026-01-10", "2026-01-12");
            enroll(rohan,  gitlab,     Enrollment.Status.COMPLETED,   "2026-01-20", "2026-01-21");
            enroll(rohan,  cyber,      Enrollment.Status.DROPPED,     "2026-03-01", null);
            enroll(sneha,  leadership, Enrollment.Status.COMPLETED,   "2026-02-01", "2026-02-04");
            enroll(sneha,  comms,      Enrollment.Status.COMPLETED,   "2026-03-10", "2026-03-12");
            enroll(sneha,  scrum,      Enrollment.Status.IN_PROGRESS, "2026-06-05", null);
            log.info("Training catalog, employees, and enrollments seeded");
        } else {
            log.info("Training data already present - skipping catalog seed");
        }

        // --- Timesheets ---
        if (timesheetRepository.count() == 0) {
            log.info("Seeding timesheets...");
            timesheetRepository.save(timesheet(priya.id(),  2026, 6, entries("1","8","2","8","3","8","4","8","5","8","8","8","9","L","10","8","11","8","12","8","15","8","16","8","17","8","18","8","19","8","22","8","23","8","24","8","25","8","26","8","29","8","30","8")));
            timesheetRepository.save(timesheet(karen.id(),  2026, 6, entries("1","8","2","8","3","8","4","8","5","8","8","8","9","8","10","8","11","8","12","8","15","8","16","8","17","8","18","8","19","HL","22","8","23","8","24","8","25","8","26","8","29","8","30","8")));
            timesheetRepository.save(timesheet(fatima.id(), 2026, 6, entries("1","8","2","L","3","L","4","8","5","8","8","8","9","8","10","8","11","8","12","8","15","8","16","8","17","8","18","8","19","8","22","8","23","8","24","8","25","8","26","8","29","8","30","8")));
            timesheetRepository.save(timesheet(rohan.id(),  2026, 6, entries("1","8","2","8","3","8","4","8","5","8","8","8","9","8","10","8","11","8","12","8","15","8","16","8","17","8","18","8","19","8","22","B","23","B","24","8","25","8","26","8","29","8","30","8")));
            timesheetRepository.save(timesheet(sneha.id(),  2026, 6, entries("1","8","2","8","3","8","4","8","5","FL","8","8","9","8","10","8","11","8","12","8","15","8","16","8","17","8","18","8","19","8","22","8","23","8","24","8","25","8","26","HL","29","8","30","8")));
            timesheetRepository.save(timesheet(sowmya.id(), 2026, 6, entries("1","8","2","8","3","8","4","8","5","8","8","8","9","8","10","8","11","8","12","8","15","8","16","8","17","8","18","8","19","8","22","8","23","8","24","8","25","8","26","8","29","8","30","8")));
            timesheetRepository.save(timesheet(deepa.id(),  2026, 6, entries("1","8","2","8","3","8","4","8","5","8","8","8","9","8","10","8","11","8","12","8","15","8","16","8","17","8","18","HL","19","8","22","8","23","8","24","8","25","8","26","8","29","8","30","8")));
            timesheetRepository.save(timesheet(rahul.id(),  2026, 6, entries("1","8","2","8","3","8","4","8","5","8","8","8","9","L","10","8","11","8","12","8","15","8","16","8","17","8","18","8","19","8","22","8","23","8","24","8","25","8","26","8","29","8","30","8")));
            timesheetRepository.save(timesheet(meera.id(),  2026, 6, entries("1","8","2","8","3","8","4","8","5","8","8","8","9","8","10","8","11","8","12","8","15","8","16","B","17","B","18","8","19","8","22","8","23","8","24","8","25","8","26","8","29","8","30","8")));
            log.info("Timesheets seeded");
        } else {
            log.info("Timesheet data already present - skipping timesheet seed");
        }

        // --- Projects & Sprints ---
        if (projectRepository.count() == 0) {
            log.info("Seeding projects and sprints...");
            seedProjects(priya, karen, sowmya, fatima, rohan, sneha, deepa, rahul, meera);
            log.info("Projects and sprints seeded");
        } else {
            log.info("Project data already present - skipping project seed");
        }

        log.info("Data seeding complete");
    }

    // -----------------------------------------------------------------------
    // Project + Sprint seeding
    // -----------------------------------------------------------------------
    private void seedProjects(Employee priya, Employee karen, Employee sowmya,
                               Employee fatima, Employee rohan, Employee sneha,
                               Employee deepa, Employee rahul, Employee meera) {

        /* -- Airbus-IT -- */

        Project nav = projectRepository.save(new Project(null,
                "Flyworks Framework", "Airbus-IT",
                "Avionics Software Tool", "ACTIVE",
                ids(priya, karen)));

        sprintRepository.save(mk(nav.id(), 1, "Sprint 16",
                "2026-04-02", "2026-06-01", 40, 40, "COMPLETED",
                List.of(
                        tk("n1s1t1", "[ARCHI] - Redesign : Apply an architecture based on a root plugin made of features as sub-plugin ",     priya,  13, "DONE",        "FEATURE"),
                        tk("n1s1t2", "[INTEGRATION] Absorb comworks-api (TL0074)",       karen,   8, "DONE",        "TASK"),
                        tk("n1s1t3", "[ARCHI] - Redesign : Scm",     priya,  8, "DONE",        "FEATURE"),
                        tk("n1s1t4", "[ARCHI] - Redesign : Ada",   karen,   8, "DONE",        "BUG"),
                        tk("n1s1t5", "[ARCHI] - Redesign : Versioning",      priya,   8, "DONE",        "TASK"),
                        tk("n1s1t6", "[ARCHI] - Redesign : Configuring",       karen,  8, "DONE", "TASK")
                ), 11));

        sprintRepository.save(mk(nav.id(), 2, "Sprint 17",
                "2026-06-29", "2026-07-17", 37, 37, "COMPLETED",
                List.of(
                        tk("n1s1t1", "[ARCHI] - Redesign : Metadata",     karen,  13, "DONE",        "FEATURE"),
                        tk("n1s1t2", "[ARCHI] - Redesign : Initialize",       priya,   8, "DONE",        "TASK"),
                        tk("n1s1t3", "[ARCHI] - Redesign : Make",     karen,  8, "DONE",        "FEATURE"),
                        tk("n1s1t4", "[ARCHI] - Redesign : Dependencies",  priya,   8, "DONE",        "BUG")

                ), 11));

        sprintRepository.save(mk(nav.id(), 3, "Sprint 18",
                "2026-06-16", "2026-07-11", 50, 28, "ACTIVE",
                List.of(
                        tk("n1s1t1", "[ARCHI] - Redesign : Publish",     karen,  13, "DONE",        "FEATURE"),
                        tk("n1s1t2", "[ARCHI] - Redesign : Dependencies",       priya,   8, "DONE",        "TASK"),
                        tk("n1s1t3", "[ARCHI] - Redesign : Make",     karen,  8, "DONE",        "FEATURE"),
                        tk("n1s1t4", "[INTEGRATION] Absorb comworks-api (TL0074)",  priya,   8, "DONE",        "BUG")
                ), 11));

        Project portal = projectRepository.save(new Project(null,
                "FMCG : Fuel Load Mass Generation", "Airbus-IT",
                "Web portal for furl mass generation", "ACTIVE",
                ids(sowmya)));

        sprintRepository.save(mk(portal.id(), 1, "Sprint 1",
                "2026-05-17", "2026-06-13", 24, 24, "COMPLETED",
                List.of(
                        tk("p1s1t1", "Login & SSO integration",   sowmya,  8, "DONE",        "FEATURE"),
                        tk("p1s1t2", "Course catalogue UI",        sowmya, 8, "DONE",        "FEATURE"),
                        tk("p1s1t3", "Video streaming player",     sowmya, 8, "DONE",        "FEATURE")

                ), 11));

        sprintRepository.save(mk(portal.id(), 2, "Sprint 2",
                "2026-06-16", "2026-07-11", 24, 24, "ACTIVE",
                List.of(
                        tk("p1s2t1", "Certificate PDF generation", sowmya,   8, "DONE",        "FEATURE"),
                        tk("p1s2t3", "Notification email service", sowmya,   5, "IN_PROGRESS", "FEATURE"),
                        tk("p1s2t5", "Offline caching support",    sowmya,   8, "TODO",        "FEATURE"),
                        tk("p1s2t7", "GDPR audit trail",           sowmya,   3, "TODO",        "TASK")
                ), 11));

        /* -- Airbus-CS -- */

        Project csApi = projectRepository.save(new Project(null,
                "Control System API", "Airbus-CS",
                "RESTful API layer for avionics control systems", "ACTIVE",
                ids(deepa, rahul)));

        sprintRepository.save(mk(csApi.id(), 1, "Sprint 1",
                "2026-02-17", "2026-02-28", 42, 40, "COMPLETED",
                List.of(
                        tk("c1s1t1", "OpenAPI 3.0 schema design",   deepa,  10, "DONE",        "TASK"),
                        tk("c1s1t2", "Auth service JWT integration", rahul,  13, "DONE",        "FEATURE"),
                        tk("c1s1t3", "CRUD endpoints - sensors",     rahul,  10, "DONE",        "FEATURE"),
                        tk("c1s1t4", "Rate limiting middleware",     deepa,   5, "DONE",        "FEATURE"),
                        tk("c1s1t5", "Fix CORS preflight error",     rahul,   2, "DONE",        "BUG"),
                        tk("c1s1t6", "API test suite setup",         deepa,   2, "IN_PROGRESS", "TASK")
                ), 11));

        sprintRepository.save(mk(csApi.id(), 2, "Sprint 2",
                "2026-04-07", "2026-04-18", 38, 35, "COMPLETED",
                List.of(
                        tk("c1s2t1", "WebSocket real-time feed",    rahul,  13, "DONE",        "FEATURE"),
                        tk("c1s2t2", "Data pagination & filtering", deepa,   8, "DONE",        "FEATURE"),
                        tk("c1s2t3", "Audit log service",           deepa,   5, "DONE",        "FEATURE"),
                        tk("c1s2t4", "Fix null pointer in parser",  rahul,   5, "DONE",        "BUG"),
                        tk("c1s2t5", "Swagger UI enhancements",     deepa,   4, "DONE",        "TASK"),
                        tk("c1s2t6", "Integration test coverage",   rahul,   3, "IN_PROGRESS", "TASK")
                ), 11));

        sprintRepository.save(mk(csApi.id(), 3, "Sprint 3",
                "2026-06-16", "2026-07-11", 44, 25, "ACTIVE",
                List.of(
                        tk("c1s3t1", "GraphQL adapter layer",       deepa,  13, "DONE",        "FEATURE"),
                        tk("c1s3t2", "Command validation pipeline", rahul,  12, "DONE",        "FEATURE"),
                        tk("c1s3t3", "Circuit breaker pattern",     deepa,   8, "IN_PROGRESS", "FEATURE"),
                        tk("c1s3t4", "Fix timeout on bulk ops",     rahul,   4, "BLOCKED",     "BUG"),
                        tk("c1s3t5", "API versioning strategy",     deepa,   4, "TODO",        "TASK"),
                        tk("c1s3t6", "Contract testing setup",      rahul,   3, "TODO",        "TASK")
                ), 11));

        Project safety = projectRepository.save(new Project(null,
                "Safety Monitoring Platform", "Airbus-CS",
                "Real-time safety event detection and alerting", "ACTIVE",
                ids(deepa, meera)));

        sprintRepository.save(mk(safety.id(), 1, "Sprint 1",
                "2026-02-17", "2026-02-28", 30, 28, "COMPLETED",
                List.of(
                        tk("s1s1t1", "Event ingestion pipeline",    deepa,  10, "DONE",        "FEATURE"),
                        tk("s1s1t2", "Alert rule engine",           meera,  10, "DONE",        "FEATURE"),
                        tk("s1s1t3", "Dashboard widgets",           meera,   5, "DONE",        "FEATURE"),
                        tk("s1s1t4", "Fix false-positive alerts",   deepa,   3, "DONE",        "BUG"),
                        tk("s1s1t5", "QA test plan creation",       meera,   2, "IN_PROGRESS", "TASK")
                ), 11));

        sprintRepository.save(mk(safety.id(), 2, "Sprint 2",
                "2026-06-16", "2026-07-11", 36, 12, "ACTIVE",
                List.of(
                        tk("s1s2t1", "ML anomaly detector",       deepa,  13, "DONE",        "FEATURE"),
                        tk("s1s2t2", "Automated QA smoke tests",  meera,   2, "IN_PROGRESS", "TASK"),
                        tk("s1s2t3", "Slack alert integration",   meera,   5, "TODO",        "FEATURE"),
                        tk("s1s2t4", "Historical event replay",   deepa,   8, "TODO",        "FEATURE"),
                        tk("s1s2t5", "Fix timezone offset bug",   meera,   3, "BLOCKED",     "BUG"),
                        tk("s1s2t6", "Performance stress test",   meera,   5, "TODO",        "TASK")
                ), 11));

        /* -- Thales -- */

        Project defense = projectRepository.save(new Project(null,
                "Defense Analytics Suite", "Thales",
                "Threat intelligence and operational analytics platform", "ACTIVE",
                ids(fatima, rohan)));

        sprintRepository.save(mk(defense.id(), 1, "Sprint 1",
                "2026-02-17", "2026-02-28", 40, 38, "COMPLETED",
                List.of(
                        tk("d1s1t1", "Data lake ingestion layer",    rohan,  13, "DONE",        "FEATURE"),
                        tk("d1s1t2", "Threat scoring algorithm",     fatima, 10, "DONE",        "FEATURE"),
                        tk("d1s1t3", "Executive dashboard UI",       fatima,  8, "DONE",        "FEATURE"),
                        tk("d1s1t4", "Fix data deduplication bug",   rohan,   5, "DONE",        "BUG"),
                        tk("d1s1t5", "QA regression coverage",       fatima,  2, "DONE",        "TASK"),
                        tk("d1s1t6", "Deployment runbook",           rohan,   2, "IN_PROGRESS", "TASK")
                ), 11));

        sprintRepository.save(mk(defense.id(), 2, "Sprint 2",
                "2026-04-07", "2026-04-18", 44, 41, "COMPLETED",
                List.of(
                        tk("d1s2t1", "Geospatial heat-map module",  fatima, 13, "DONE",        "FEATURE"),
                        tk("d1s2t2", "Role-based access control",   rohan,  10, "DONE",        "FEATURE"),
                        tk("d1s2t3", "PDF export reports",          fatima,  8, "DONE",        "FEATURE"),
                        tk("d1s2t4", "Fix chart render flicker",    fatima,  5, "DONE",        "BUG"),
                        tk("d1s2t5", "ElasticSearch optimisation",  rohan,   5, "DONE",        "TASK"),
                        tk("d1s2t6", "Accessibility fixes",         fatima,  3, "IN_PROGRESS", "TASK")
                ), 11));

        sprintRepository.save(mk(defense.id(), 3, "Sprint 3",
                "2026-06-16", "2026-07-11", 48, 22, "ACTIVE",
                List.of(
                        tk("d1s3t1", "Predictive threat model v2",   rohan,  13, "DONE",        "FEATURE"),
                        tk("d1s3t2", "Real-time alert pipeline",     fatima,  9, "DONE",        "FEATURE"),
                        tk("d1s3t3", "Multi-tenant data isolation",  rohan,  10, "IN_PROGRESS", "FEATURE"),
                        tk("d1s3t4", "Fix RBAC privilege escalation",fatima,  5, "BLOCKED",     "BUG"),
                        tk("d1s3t5", "Compliance audit logging",     rohan,   6, "TODO",        "TASK"),
                        tk("d1s3t6", "Chaos engineering tests",      fatima,  5, "TODO",        "TASK")
                ), 11));

        Project radar = projectRepository.save(new Project(null,
                "Radar Integration Module", "Thales",
                "Sensor fusion and radar data normalisation layer", "ACTIVE",
                ids(sneha, rohan, fatima)));

        sprintRepository.save(mk(radar.id(), 1, "Sprint 1",
                "2026-02-17", "2026-02-28", 36, 34, "COMPLETED",
                List.of(
                        tk("r1s1t1", "Radar data parser",          rohan,  13, "DONE",        "FEATURE"),
                        tk("r1s1t2", "Sensor fusion algorithm",    sneha,  10, "DONE",        "FEATURE"),
                        tk("r1s1t3", "Data normalisation layer",   fatima,  8, "DONE",        "FEATURE"),
                        tk("r1s1t4", "Fix signal noise filter",    rohan,   3, "DONE",        "BUG"),
                        tk("r1s1t5", "Integration test harness",   sneha,   2, "IN_PROGRESS", "TASK")
                ), 11));

        sprintRepository.save(mk(radar.id(), 2, "Sprint 2",
                "2026-06-16", "2026-07-11", 42, 18, "ACTIVE",
                List.of(
                        tk("r1s2t1", "Multi-band frequency tuner",  rohan,  13, "DONE",        "FEATURE"),
                        tk("r1s2t2", "Track correlation engine",    sneha,   5, "DONE",        "FEATURE"),
                        tk("r1s2t3", "Visualisation overlay",       fatima, 10, "IN_PROGRESS", "FEATURE"),
                        tk("r1s2t4", "Fix kalman filter drift",     rohan,   4, "IN_PROGRESS", "BUG"),
                        tk("r1s2t5", "Performance benchmarks",      sneha,   5, "TODO",        "TASK"),
                        tk("r1s2t6", "Documentation & runbook",     fatima,  5, "TODO",        "TASK")
                ), 11));
    }

    // -----------------------------------------------------------------------
    // Sprint factory
    // -----------------------------------------------------------------------
    private Sprint mk(String projectId, int num, String name,
                      String start, String end,
                      int total, int completed, String status,
                      List<SprintTask> tasks, int entries) {
        return new Sprint(null, projectId, num, name,
                LocalDate.parse(start), LocalDate.parse(end),
                total, completed, status, tasks,
                burndown(LocalDate.parse(start), total, completed, entries));
    }

    private SprintTask tk(String id, String title, Employee assignee,
                           int pts, String status, String type) {
        return new SprintTask(id, title, assignee.id(), assignee.name(), pts, status, type);
    }

    private List<String> ids(Employee... employees) {
        List<String> result = new ArrayList<>();
        for (Employee e : employees) if (e != null) result.add(e.id());
        return result;
    }

    // Generates realistic burndown data over `numEntries` working days
    private List<BurndownEntry> burndown(LocalDate start, int total, int completed, int numEntries) {
        List<BurndownEntry> result = new ArrayList<>();
        int[] jitter = {0, 2, -1, 1, -2, 3, 0, -1, 2, -1, 0};
        int finalRemaining = total - completed;
        LocalDate d = start;
        for (int i = 0; i < numEntries; i++) {
            while (d.getDayOfWeek().getValue() > 5) d = d.plusDays(1);
            double pct = numEntries > 1 ? (double) i / (numEntries - 1) : 1.0;
            int remaining = total - (int) (completed * pct) + jitter[i % jitter.length];
            remaining = Math.max(finalRemaining, Math.min(total, remaining));
            result.add(new BurndownEntry(d, remaining));
            d = d.plusDays(1);
        }
        return result;
    }

    // -----------------------------------------------------------------------
    // Team helpers
    // -----------------------------------------------------------------------
    private void ensureTeam(String id, String name) {
        if (teamRepository.existsById(id)) return;
        teamRepository.save(new Team(id, name));
    }

    // -----------------------------------------------------------------------
    // Employee helpers
    // -----------------------------------------------------------------------
    private Employee ensureEmployee(String name, String email, String role, String team, String systemRole) {
        String targetRole = systemRole != null ? systemRole : "EMPLOYEE";
        return employeeRepository.findAll().stream()
                .filter(e -> email.equals(e.email()))
                .findFirst()
                .map(existing -> {
                    if (!targetRole.equals(existing.systemRole()))
                        return employeeRepository.save(
                                new Employee(existing.id(), existing.name(), existing.email(),
                                        existing.role(), existing.team(), targetRole));
                    return existing;
                })
                .orElseGet(() -> employeeRepository.save(
                        new Employee(null, name, email, role, team, targetRole)));
    }

    // -----------------------------------------------------------------------
    // Timesheet helpers
    // -----------------------------------------------------------------------
    private Timesheet timesheet(String employeeId, int year, int month, Map<String, String> e) {
        return new Timesheet(null, employeeId, year, month, e);
    }

    private Map<String, String> entries(String... kv) {
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < kv.length - 1; i += 2) map.put(kv[i], kv[i + 1]);
        return map;
    }

    // -----------------------------------------------------------------------
    // Training / Enrollment helpers
    // -----------------------------------------------------------------------
    private Training byHeading(List<Training> list, String heading) {
        return list.stream().filter(t -> t.heading().equals(heading)).findFirst()
                .orElseThrow(() -> new IllegalStateException("Seed training not found: " + heading));
    }

    private void enroll(Employee emp, Training tr, Enrollment.Status status,
                        String enrolledAt, String completedAt) {
        enrollmentRepository.save(new Enrollment(null, emp.id(), tr.id(), status,
                LocalDate.parse(enrolledAt),
                completedAt == null ? null : LocalDate.parse(completedAt)));
    }

    private Training t(String heading, String url, Training.Category category) {
        return new Training(null, heading, url, category, List.of());
    }
}
