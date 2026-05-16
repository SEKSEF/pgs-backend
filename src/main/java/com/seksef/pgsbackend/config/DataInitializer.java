package com.seksef.pgsbackend.config;

import com.seksef.pgsbackend.entity.*;
import com.seksef.pgsbackend.enums.*;
import com.seksef.pgsbackend.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository              userRepository;
    private final StudentProfileRepository    studentProfileRepository;
    private final CompanyProfileRepository    companyProfileRepository;
    private final SupervisorProfileRepository supervisorProfileRepository;
    private final InternshipOfferRepository   internshipOfferRepository;
    private final ApplicationRepository       applicationRepository;
    private final InternshipRepository        internshipRepository;
    private final PasswordEncoder             passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (studentProfileRepository.count() > 0) {
            log.info("[Seed] Données déjà présentes — seeding ignoré.");
            return;
        }

        log.info("[Seed] Démarrage de l'initialisation des données...");

        ensureAdmin();
        List<CompanyProfile>    companies    = seedCompanies();
        List<StudentProfile>    students     = seedStudents();
        List<SupervisorProfile> supervisors  = seedSupervisors();
        List<InternshipOffer>   offers       = seedOffers(companies);
        List<Application>       applications = seedApplications(students, offers);
        seedInternships(applications, supervisors);

        log.info("[Seed] Terminé — {} entreprises, {} étudiants, {} offres, {} candidatures.",
                companies.size(), students.size(), offers.size(), applications.size());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // ADMIN
    // ─────────────────────────────────────────────────────────────────────────

    private void ensureAdmin() {
        if (!userRepository.existsByEmail("admin@pgs.com")) {
            userRepository.save(User.builder()
                    .email("admin@pgs.com")
                    .password(passwordEncoder.encode("admin123"))
                    .firstName("Admin")
                    .lastName("PGS")
                    .role(Role.ADMIN)
                    .build());
        }
        log.info("[Seed] Administrateur prêt (admin@pgs.com / admin123).");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // ENTREPRISES
    // ─────────────────────────────────────────────────────────────────────────

    private List<CompanyProfile> seedCompanies() {
        record C(String name, String industry, String city, String cityCode,
                 String website, String address, String desc) {}

        List<C> data = List.of(
            new C("Capgemini Maroc",
                "Conseil en Technologie de l'Information",
                "Casablanca", "5 22",
                "https://www.capgemini.com/ma",
                "Casablanca Technopark, Route de Nouaceur, Casablanca",
                "Leader mondial en conseil et services numériques, Capgemini Maroc accompagne " +
                "les entreprises dans leur transformation digitale avec des solutions innovantes " +
                "en cloud, data et intelligence artificielle. Présent au Maroc depuis plus de " +
                "15 ans, le cabinet compte plus de 800 collaborateurs dédiés à l'excellence."),

            new C("Orange Maroc",
                "Télécommunications",
                "Casablanca", "5 22",
                "https://www.orange.ma",
                "180, Boulevard d'Anfa, Casablanca",
                "Orange Maroc est l'un des principaux opérateurs de télécommunications du " +
                "royaume, proposant des services mobiles, fixes, internet haut débit et des " +
                "solutions B2B pour les entreprises. Le groupe investit massivement dans le " +
                "déploiement de la 5G et la fibre optique au niveau national."),

            new C("Attijariwafa Bank",
                "Banque et Services Financiers",
                "Casablanca", "5 22",
                "https://www.attijariwafabank.com",
                "2, Boulevard Moulay Youssef, Casablanca",
                "Premier groupe bancaire et financier du Maroc et d'Afrique, Attijariwafa Bank " +
                "accompagne ses clients particuliers, professionnels et entreprises avec une " +
                "gamme complète de produits financiers. Avec une présence dans 25 pays africains, " +
                "le groupe figure parmi les 500 premières banques mondiales."),

            new C("OCP Group",
                "Industrie Chimique et Mines",
                "Casablanca", "5 22",
                "https://www.ocpgroup.ma",
                "2, Rue Al Abtal, Hay Erraha, Casablanca",
                "Leader mondial dans l'extraction et la valorisation du phosphate, OCP Group " +
                "est un acteur clé de l'agriculture mondiale à travers ses engrais phosphatés " +
                "de haute qualité. Entreprise innovante et engagée dans le développement " +
                "durable, OCP investit massivement dans la recherche et le numérique."),

            new C("Maroc Telecom",
                "Télécommunications",
                "Rabat", "5 37",
                "https://www.iam.ma",
                "Avenue Annakhil, Hay Riad, Rabat",
                "Maroc Telecom est l'opérateur historique des télécommunications au Maroc, " +
                "offrant une couverture nationale en mobile, fixe, internet ADSL et fibre " +
                "optique. Premier opérateur télécom africain en termes de chiffre d'affaires, " +
                "il est présent dans 10 pays d'Afrique subsaharienne."),

            new C("Wafaassurance",
                "Assurance et Prévoyance",
                "Casablanca", "5 22",
                "https://www.wafaassurance.ma",
                "1, Boulevard Abdelmoumen, Casablanca",
                "Filiale du groupe Attijariwafa Bank, Wafaassurance est une compagnie " +
                "d'assurance de référence au Maroc proposant des solutions vie, prévoyance, " +
                "santé et IARD. Avec plus de 2 millions de clients, elle figure parmi les " +
                "leaders du marché marocain de l'assurance."),

            new C("CGI Maroc",
                "Services Numériques et Conseil",
                "Casablanca", "5 22",
                "https://www.cgi.com/maroc",
                "Immeuble Zénith, 7ème étage, Sidi Maarouf, Casablanca",
                "CGI Maroc propose des services de conseil en management et technologie de " +
                "l'information, avec une expertise reconnue dans les secteurs bancaire, " +
                "télécoms et secteur public. Membre du groupe CGI, 3ème SSII mondiale, " +
                "l'entité marocaine compte plus de 500 experts certifiés."),

            new C("Managem Group",
                "Mines et Métallurgie",
                "Casablanca", "5 22",
                "https://www.managemgroup.com",
                "Twin Center, Tour A, Boulevard Zerktouni, Casablanca",
                "Groupe minier marocain de référence, Managem opère dans l'extraction et " +
                "la valorisation des métaux précieux et de base à travers l'Afrique. Présent " +
                "dans 7 pays africains, le groupe mise sur l'innovation et la transition " +
                "énergétique pour réduire son empreinte carbone.")
        );

        List<CompanyProfile> result = new ArrayList<>();
        for (int i = 0; i < data.size(); i++) {
            C c = data.get(i);
            User user = userRepository.save(User.builder()
                    .email("entreprise" + (i + 1) + "@pgs.com")
                    .password(passwordEncoder.encode("password123"))
                    .firstName(c.name())
                    .lastName("")
                    .role(Role.COMPANY)
                    .build());

            result.add(companyProfileRepository.save(CompanyProfile.builder()
                    .user(user)
                    .companyName(c.name())
                    .description(c.desc())
                    .industry(c.industry())
                    .website(c.website())
                    .phone(FakerUtils.officePhone(c.cityCode()))
                    .address(c.address())
                    .build()));
        }
        log.info("[Seed] {} entreprises créées.", result.size());
        return result;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // ÉTUDIANTS
    // ─────────────────────────────────────────────────────────────────────────

    private List<StudentProfile> seedStudents() {
        // {prénom, nom, spécialisation, université}
        String[][] data = {
            {"Youssef",  "Benali",     "Génie Logiciel et Systèmes d'Information",
                "ENSIAS — École Nationale Supérieure d'Informatique et d'Analyse des Systèmes"},
            {"Fatima",   "El Idrissi", "Intelligence Artificielle et Data Science",
                "École Mohammadia d'Ingénieurs (EMI)"},
            {"Mehdi",    "Moussaoui",  "Réseaux et Télécommunications",
                "ENSA Casablanca — École Nationale des Sciences Appliquées"},
            {"Amina",    "Tazi",       "Finance d'Entreprise et Marchés Financiers",
                "ENCG Casablanca — École Nationale de Commerce et de Gestion"},
            {"Karim",    "Cherkaoui",  "Marketing Digital et E-Commerce",
                "ISCAE Casablanca — Institut Supérieur de Commerce et d'Administration des Entreprises"},
            {"Nadia",    "Lahlou",     "Génie Industriel et Logistique",
                "ENSEM — École Nationale Supérieure d'Électricité et de Mécanique"},
            {"Rachid",   "Benmoussa",  "Cybersécurité et Systèmes d'Information",
                "ENSIAS — École Nationale Supérieure d'Informatique et d'Analyse des Systèmes"},
            {"Houda",    "Fassi",      "Data Engineering et Big Data",
                "INSEA — Institut National de Statistique et d'Économie Appliquée"},
            {"Amine",    "Kettani",    "Cloud Computing et DevOps",
                "École Mohammadia d'Ingénieurs (EMI)"},
            {"Sara",     "Berrada",    "Ressources Humaines et Management des Organisations",
                "ENCG Casablanca — École Nationale de Commerce et de Gestion"},
            {"Hamza",    "Alami",      "Développement Web et Applications Mobiles",
                "ENSA Rabat — École Nationale des Sciences Appliquées"},
            {"Zineb",    "Bensouda",   "Intelligence Artificielle et Machine Learning",
                "EST Casablanca — École Supérieure de Technologie"},
            {"Omar",     "Naciri",     "Finance Quantitative et Gestion des Risques",
                "INSEA — Institut National de Statistique et d'Économie Appliquée"},
            {"Leila",    "Ziani",      "Génie des Systèmes Embarqués",
                "ENSA Marrakech — École Nationale des Sciences Appliquées"},
            {"Ayoub",    "Benhaddou",  "Sécurité des Réseaux et Cryptographie",
                "ENSIAS — École Nationale Supérieure d'Informatique et d'Analyse des Systèmes"}
        };

        List<StudentProfile> result = new ArrayList<>();
        for (int i = 0; i < data.length; i++) {
            String firstName = data[i][0];
            String lastName  = data[i][1];
            String spec      = data[i][2];
            String univ      = data[i][3];
            int    year      = 2021 + (i % 4);
            String stuNum    = "ETU" + year + String.format("%04d", 1000 + i * 37);
            String email     = firstName.toLowerCase() + "."
                             + lastName.toLowerCase().replaceAll("[^a-z]", "")
                             + (i + 1) + "@pgs.com";

            User user = userRepository.save(User.builder()
                    .email(email)
                    .password(passwordEncoder.encode("password123"))
                    .firstName(firstName)
                    .lastName(lastName)
                    .role(Role.STUDENT)
                    .build());

            result.add(studentProfileRepository.save(StudentProfile.builder()
                    .user(user)
                    .studentNumber(stuNum)
                    .university(univ)
                    .specialization(spec)
                    .cvUrl(FakerUtils.cvUrl(stuNum))
                    .phone(FakerUtils.mobilePhone())
                    .build()));
        }
        log.info("[Seed] {} étudiants créés.", result.size());
        return result;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // ENCADRANTS
    // ─────────────────────────────────────────────────────────────────────────

    private List<SupervisorProfile> seedSupervisors() {
        record S(String first, String last, String dept, String spec, String cityCode) {}

        List<S> data = List.of(
            new S("Ahmed",    "Bensouda",  "Département Informatique",
                "Intelligence Artificielle et Machine Learning",    "5 37"),
            new S("Fatima",   "El Ouafi",  "Département Réseaux et Sécurité",
                "Sécurité des Systèmes d'Information et Cryptographie", "5 22"),
            new S("Khalid",   "Moufid",    "Département Génie Industriel",
                "Optimisation des Systèmes et Recherche Opérationnelle", "5 22"),
            new S("Samira",   "Benkirane", "Département Finance et Économie",
                "Finance Quantitative et Gestion des Risques",      "5 22"),
            new S("Mustapha", "Laaziri",   "Département Informatique",
                "Systèmes Distribués et Cloud Computing",           "5 37")
        );

        List<SupervisorProfile> result = new ArrayList<>();
        for (int i = 0; i < data.size(); i++) {
            S s = data.get(i);
            User user = userRepository.save(User.builder()
                    .email("encadrant" + (i + 1) + "@pgs.com")
                    .password(passwordEncoder.encode("password123"))
                    .firstName("Prof. " + s.first())
                    .lastName(s.last())
                    .role(Role.SUPERVISOR)
                    .build());

            result.add(supervisorProfileRepository.save(SupervisorProfile.builder()
                    .user(user)
                    .department(s.dept())
                    .specialization(s.spec())
                    .phone(FakerUtils.officePhone(s.cityCode()))
                    .build()));
        }
        log.info("[Seed] {} encadrants créés.", result.size());
        return result;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // OFFRES DE STAGE
    // ─────────────────────────────────────────────────────────────────────────

    private List<InternshipOffer> seedOffers(List<CompanyProfile> companies) {
        record T(String title, String domain, String skills, String desc, int months) {}

        List<T> templates = List.of(
            new T("Stage Développeur Full-Stack (React / Spring Boot)",
                "Développement Logiciel",
                "Java 17, Spring Boot, React.js, PostgreSQL, REST API, Git",
                "Dans le cadre du renforcement de notre équipe technique, nous recherchons un(e) " +
                "stagiaire développeur Full-Stack. Vous participerez au développement de nouvelles " +
                "fonctionnalités sur notre plateforme web, en travaillant sur le front-end avec " +
                "React.js et le back-end avec Spring Boot. Vous serez intégré(e) dans une équipe " +
                "Agile dynamique et contribuerez à des projets concrets à fort impact métier.", 6),

            new T("Stage Ingénieur Data Science & Intelligence Artificielle",
                "Data Science",
                "Python, Scikit-learn, TensorFlow, Pandas, SQL, Power BI, Git",
                "Rejoignez notre laboratoire de données pour développer et optimiser des modèles " +
                "prédictifs dans le cadre de projets stratégiques. Vos missions incluront la " +
                "collecte et le nettoyage des données, l'entraînement de modèles de machine learning, " +
                "ainsi que la création de dashboards interactifs pour la prise de décision.", 5),

            new T("Stage Analyste Financier & Contrôle de Gestion",
                "Finance et Comptabilité",
                "Excel avancé, SAP, Analyse financière, Reporting, Power BI, VBA",
                "Au sein de la Direction Financière, vous assisterez les équipes dans l'élaboration " +
                "des tableaux de bord, l'analyse des écarts budgétaires et la préparation des " +
                "reportings mensuels à destination du comité de direction. Rigueur analytique et " +
                "maîtrise d'Excel sont indispensables pour réussir dans ce poste.", 4),

            new T("Stage Ingénieur Cybersécurité & SOC",
                "Cybersécurité",
                "Pentesting, SIEM, Splunk, Linux, Python, ISO 27001, Firewall, Wireshark",
                "Intégré(e) à notre équipe SOC (Security Operations Center), vous participerez aux " +
                "audits de sécurité, à la surveillance des incidents de sécurité en temps réel et " +
                "à la mise en place de politiques de sécurité conformes à la norme ISO 27001. " +
                "Une passion pour la cybersécurité et une curiosité technique avérée sont requises.", 6),

            new T("Stage Marketing Digital & Community Management",
                "Marketing Digital",
                "Google Analytics, SEO/SEA, Canva, Copywriting, HubSpot, Réseaux sociaux",
                "Nous recherchons un(e) stagiaire créatif(ve) et dynamique pour renforcer notre " +
                "présence digitale. Vous serez en charge de la création de contenus engageants pour " +
                "nos réseaux sociaux, de l'optimisation SEO de notre site web et de l'analyse des " +
                "KPIs de nos campagnes marketing via Google Analytics.", 3),

            new T("Stage Développeur Mobile Flutter",
                "Développement Mobile",
                "Flutter, Dart, Firebase, REST API, Git, Android Studio, iOS",
                "Dans le cadre du développement de notre application mobile grand public, nous " +
                "recherchons un(e) stagiaire développeur Flutter. Vous contribuerez au développement " +
                "de nouvelles fonctionnalités, à l'intégration des APIs back-end, à l'optimisation " +
                "des performances et aux tests end-to-end sur iOS et Android.", 5),

            new T("Stage Ingénieur Réseaux & Télécommunications",
                "Télécommunications",
                "Cisco IOS, OSPF/BGP, MPLS, LTE/5G, Wireshark, Linux, Python, Nagios",
                "Au sein de notre direction technique, vous participerez à la maintenance et à " +
                "l'optimisation de notre infrastructure réseau nationale. Vous interviendrez sur " +
                "des projets de déploiement fibre optique, de configuration d'équipements Cisco, " +
                "de supervision réseau et de migration vers la 5G.", 6),

            new T("Stage Chargé(e) de Ressources Humaines",
                "Ressources Humaines",
                "Recrutement, SIRH, Droit du travail marocain, Pack Office, Communication RH",
                "Vous intégrerez notre Direction des Ressources Humaines et participerez aux " +
                "processus de recrutement (sourcing, entretiens, intégration), à la mise à jour " +
                "des procédures RH et au suivi administratif des collaborateurs. Sens de la " +
                "confidentialité et excellentes capacités relationnelles sont essentiels.", 4),

            new T("Stage Cloud & DevOps Engineer",
                "Cloud Computing",
                "AWS ou Azure, Docker, Kubernetes, Terraform, CI/CD Jenkins, Linux, Python",
                "Rejoignez notre équipe Cloud & Infrastructure pour participer à la migration de " +
                "nos applications monolithiques vers une architecture microservices cloud-native. " +
                "Vous automatiserez les pipelines CI/CD, déploierez des infrastructures scalables " +
                "avec Kubernetes et rédigerez des templates Terraform pour AWS.", 6),

            new T("Stage Ingénieur Génie Civil & Suivi de Chantier",
                "Génie Civil",
                "AutoCAD, Revit, BIM, MS Project, Béton armé, Topographie, Normes NM",
                "Vous intégrerez nos équipes de suivi de chantier pour participer à la conception " +
                "et au suivi de projets immobiliers et d'infrastructure. Vos missions incluront " +
                "la réalisation de plans AutoCAD/Revit, le suivi des travaux selon les normes " +
                "marocaines NM et la rédaction de rapports d'avancement hebdomadaires.", 5),

            new T("Stage Développeur Backend Java & Microservices",
                "Développement Logiciel",
                "Java 17, Spring Boot, Microservices, Apache Kafka, Docker, PostgreSQL, OpenAPI",
                "Au sein de notre équipe d'architecture, vous participerez au développement et à " +
                "l'optimisation de nos microservices en production. Vous travaillerez sur des " +
                "problématiques de scalabilité, de performance et d'intégration d'événements via " +
                "Kafka dans un environnement cloud-native moderne.", 6),

            new T("Stage Analyste Risques & Actuariat",
                "Assurance et Actuariat",
                "R, Python, Excel, Statistiques, Modèles actuariels, Solvabilité II, SAS",
                "Intégré(e) à notre direction des risques, vous assisterez nos actuaires dans " +
                "l'analyse des portefeuilles de risques, la modélisation des sinistres et la " +
                "production de rapports réglementaires Solvabilité II. Une formation solide en " +
                "actuariat, statistiques ou mathématiques appliquées est indispensable.", 5)
        );

        String[] cities = {"Casablanca", "Rabat", "Marrakech", "Fès", "Agadir", "Tanger"};
        LocalDate today = LocalDate.now();
        List<InternshipOffer> result = new ArrayList<>();

        for (int ci = 0; ci < companies.size(); ci++) {
            CompanyProfile company = companies.get(ci);
            int offerCount = FakerUtils.between(3, 5);

            for (int oi = 0; oi < offerCount; oi++) {
                T t = templates.get((ci * 4 + oi) % templates.size());

                // 70 % ACTIVE · 20 % CLOSED · 10 % EXPIRED
                int roll = FakerUtils.RNG.nextInt(10);
                OfferStatus status = (roll < 7) ? OfferStatus.ACTIVE
                                   : (roll < 9) ? OfferStatus.CLOSED
                                                : OfferStatus.EXPIRED;

                LocalDate start = today.plusMonths(FakerUtils.between(1, 4));
                LocalDate end   = start.plusMonths(t.months());

                result.add(internshipOfferRepository.save(InternshipOffer.builder()
                        .title(t.title())
                        .description(t.desc())
                        .requiredSkills(t.skills())
                        .domain(t.domain())
                        .location(FakerUtils.pick(cities))
                        .startDate(start)
                        .endDate(end)
                        .durationMonths(t.months())
                        .status(status)
                        .company(company)
                        .build()));
            }
        }
        log.info("[Seed] {} offres de stage créées.", result.size());
        return result;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // CANDIDATURES
    // ─────────────────────────────────────────────────────────────────────────

    private List<Application> seedApplications(List<StudentProfile> students,
                                               List<InternshipOffer> offers) {
        // All three templates use the same argument order: (spécialisation, titre, domaine)
        String[] letters = {
            "Madame, Monsieur,\n\n"
            + "Actuellement étudiant(e) en %s, je me permets de vous adresser ma candidature "
            + "pour le stage intitulé « %s » au sein de votre entreprise.\n\n"
            + "Très motivé(e) par le domaine %s, je suis convaincu(e) que cette expérience me "
            + "permettra de mettre en pratique mes connaissances théoriques tout en contribuant "
            + "activement à vos projets. Mon cursus m'a permis de développer des compétences "
            + "solides ainsi qu'une grande capacité d'adaptation.\n\n"
            + "Dans l'espoir que ma candidature retienne votre attention, je reste disponible "
            + "pour un entretien à votre convenance.\n\nCordialement,",

            "Madame, Monsieur,\n\n"
            + "En formation de %s, je me permets de vous soumettre ma candidature pour le "
            + "stage « %s » que vous proposez. Je recherche une expérience enrichissante pour "
            + "approfondir mes compétences dans le domaine %s.\n\n"
            + "Votre réputation dans le secteur et vos projets innovants m'ont particulièrement "
            + "attiré(e). Je suis prêt(e) à m'investir pleinement dans les missions confiées "
            + "et à apporter rigueur et enthousiasme à votre équipe.\n\n"
            + "Bien cordialement,",

            "Madame, Monsieur,\n\n"
            + "Étudiant(e) en %s, c'est avec un vif intérêt que j'ai découvert votre offre de "
            + "stage « %s ». Ce poste correspond parfaitement à mes aspirations professionnelles "
            + "dans le secteur %s.\n\n"
            + "Rigoureux(se), autonome et doté(e) d'un excellent sens du travail en équipe, je "
            + "suis convaincu(e) de pouvoir apporter une réelle valeur ajoutée à votre structure "
            + "et de progresser significativement au cours de cette expérience.\n\n"
            + "Dans l'attente de votre retour, veuillez agréer l'expression de mes salutations "
            + "distinguées."
        };

        String[] rejectionNotes = {
            "Profil ne correspondant pas aux critères requis pour ce stage.",
            "Candidature retenue pour un autre profil plus expérimenté.",
            "Niveau insuffisant dans les compétences techniques demandées.",
            "Le calendrier de disponibilité ne correspond pas aux besoins de l'entreprise.",
            "Dossier incomplet — CV non joint ou non conforme aux exigences."
        };

        String[] acceptanceNotes = {
            "Excellent dossier académique. Candidature validée par le responsable RH.",
            "Profil très intéressant. Stage confirmé sous réserve de signature de la convention.",
            "Compétences techniques solides correspondant aux attentes. Convoqué(e) pour entretien.",
            "Très bonne lettre de motivation et parcours cohérent. Accueil confirmé.",
            "Candidature retenue après revue du CV. Contact en cours pour formalisation du dossier."
        };

        List<InternshipOffer> eligible = offers.stream()
                .filter(o -> o.getStatus() != OfferStatus.EXPIRED)
                .toList();

        List<Application> result = new ArrayList<>();
        Set<String>        used   = new HashSet<>();

        for (StudentProfile student : students) {
            int quota = FakerUtils.between(2, 5);
            List<InternshipOffer> pool = new ArrayList<>(eligible);
            Collections.shuffle(pool, FakerUtils.RNG);

            int submitted = 0;
            for (InternshipOffer offer : pool) {
                if (submitted >= quota) break;
                String key = student.getId() + ":" + offer.getId();
                if (used.contains(key)) continue;
                used.add(key);

                // 40 % PENDING · 35 % ACCEPTED · 25 % REJECTED
                int roll = FakerUtils.RNG.nextInt(20);
                ApplicationStatus status = (roll < 8)  ? ApplicationStatus.PENDING
                                         : (roll < 15) ? ApplicationStatus.ACCEPTED
                                                       : ApplicationStatus.REJECTED;

                String letter = String.format(
                        FakerUtils.pick(letters),
                        student.getSpecialization(),
                        offer.getTitle(),
                        offer.getDomain());

                String notes = switch (status) {
                    case REJECTED -> FakerUtils.pick(rejectionNotes);
                    case ACCEPTED -> FakerUtils.pick(acceptanceNotes);
                    default       -> null;
                };

                result.add(applicationRepository.save(Application.builder()
                        .student(student)
                        .offer(offer)
                        .coverLetter(letter)
                        .status(status)
                        .adminNotes(notes)
                        .build()));
                submitted++;
            }
        }
        log.info("[Seed] {} candidatures créées.", result.size());
        return result;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // STAGES
    // ─────────────────────────────────────────────────────────────────────────

    private void seedInternships(List<Application> applications,
                                 List<SupervisorProfile> supervisors) {
        String[] ongoingNotes = {
            "L'étudiant(e) s'intègre très bien dans l'équipe. Progression satisfaisante "
            + "observée jusqu'à présent, avec une bonne prise d'initiative.",
            "Démarrage prometteur. L'étudiant(e) pose les bonnes questions et monte en "
            + "compétences rapidement sur les outils de l'entreprise.",
            "À mi-parcours, les objectifs intermédiaires sont atteints. Très bon esprit "
            + "d'équipe et grande implication dans les tâches confiées.",
            "Bonne montée en compétences constatée. L'encadrement nécessaire est minimal, "
            + "l'étudiant(e) fait preuve d'autonomie et de rigueur."
        };

        String[] completedNotes = {
            "Stage mené avec sérieux et professionnalisme. Les livrables ont été remis dans "
            + "les délais impartis avec une qualité très satisfaisante. Je recommande ce(tte) "
            + "étudiant(e) pour toute opportunité professionnelle future.",
            "Excellente prestation. L'étudiant(e) a fait preuve d'une grande autonomie et "
            + "apporté des solutions innovantes appréciées de l'ensemble de l'équipe.",
            "Objectifs fixés en début de stage atteints et largement dépassés. Rapport de "
            + "stage de très bonne qualité. Je recommande ce profil sans aucune réserve.",
            "Stage concluant. Compétences techniques et relationnelles au rendez-vous. "
            + "L'étudiant(e) a su contribuer à un projet réel à forte valeur ajoutée.",
            "Très bonne maîtrise des technologies utilisées dès la première semaine. "
            + "L'intégration a été rapide et la contribution au projet a été significative."
        };

        String[] interruptedNotes = {
            "Stage interrompu à la demande de l'étudiant(e) pour des raisons personnelles. "
            + "Le dossier a été transmis au service académique pour traitement.",
            "Interruption du stage suite à un problème de santé déclaré. La convention a été "
            + "suspendue en accord avec l'établissement de formation.",
            "Stage suspendu d'un commun accord — calendrier universitaire incompatible "
            + "avec les contraintes de fin de semestre. Report envisagé."
        };

        List<Application> accepted = applications.stream()
                .filter(a -> a.getStatus() == ApplicationStatus.ACCEPTED)
                .toList();

        int count = 0;
        for (int i = 0; i < accepted.size(); i++) {
            Application      app  = accepted.get(i);
            SupervisorProfile sup = supervisors.get(i % supervisors.size());
            InternshipOffer   off = app.getOffer();

            LocalDate start  = off.getStartDate() != null
                               ? off.getStartDate()
                               : LocalDate.now().plusMonths(1);
            int       months = off.getDurationMonths() != null ? off.getDurationMonths() : 4;
            LocalDate end    = start.plusMonths(months);

            // 50 % ONGOING · 40 % COMPLETED · 10 % INTERRUPTED
            int roll = FakerUtils.RNG.nextInt(10);
            InternshipStatus status = (roll < 5) ? InternshipStatus.ONGOING
                                    : (roll < 9) ? InternshipStatus.COMPLETED
                                                 : InternshipStatus.INTERRUPTED;

            String notes = switch (status) {
                case ONGOING      -> FakerUtils.pick(ongoingNotes);
                case COMPLETED    -> FakerUtils.pick(completedNotes);
                case INTERRUPTED  -> FakerUtils.pick(interruptedNotes);
            };

            String reportUrl = (status == InternshipStatus.COMPLETED)
                    ? FakerUtils.reportUrl(app.getStudent().getStudentNumber(), start.getYear())
                    : null;

            internshipRepository.save(Internship.builder()
                    .application(app)
                    .supervisor(sup)
                    .status(status)
                    .startDate(start)
                    .endDate(end)
                    .reportUrl(reportUrl)
                    .supervisorNotes(notes)
                    .build());
            count++;
        }
        log.info("[Seed] {} stages créés.", count);
    }
}
