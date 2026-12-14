package cm.savoirplus.core.seed;

import cm.savoirplus.core.model.Chapter;
import cm.savoirplus.core.model.Cycle;
import cm.savoirplus.core.model.EducationSystem;
import cm.savoirplus.core.model.Lesson;
import cm.savoirplus.core.model.LessonStatus;
import cm.savoirplus.core.model.SchoolClass;
import cm.savoirplus.core.model.Subject;
import cm.savoirplus.core.model.User;
import cm.savoirplus.core.model.UserRole;
import cm.savoirplus.core.model.VideoType;
import cm.savoirplus.core.repository.ChapterRepository;
import cm.savoirplus.core.repository.CycleRepository;
import cm.savoirplus.core.repository.EducationSystemRepository;
import cm.savoirplus.core.repository.LessonRepository;
import cm.savoirplus.core.repository.SchoolClassRepository;
import cm.savoirplus.core.repository.SubjectRepository;
import cm.savoirplus.core.repository.UserRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Charge des données de démonstration idempotentes uniquement sous le profil dev.
 * Les adresses vidéo sont factices et marquées PROVISOIRE.
 */
@Component
@Profile("dev")
public class DemoDataLoader implements ApplicationRunner {

    private final EducationSystemRepository systemRepository;
    private final CycleRepository cycleRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final SubjectRepository subjectRepository;
    private final ChapterRepository chapterRepository;
    private final LessonRepository lessonRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final Clock utcClock;

    public DemoDataLoader(
            EducationSystemRepository systemRepository,
            CycleRepository cycleRepository,
            SchoolClassRepository schoolClassRepository,
            SubjectRepository subjectRepository,
            ChapterRepository chapterRepository,
            LessonRepository lessonRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            Clock utcClock) {
        this.systemRepository = systemRepository;
        this.cycleRepository = cycleRepository;
        this.schoolClassRepository = schoolClassRepository;
        this.subjectRepository = subjectRepository;
        this.chapterRepository = chapterRepository;
        this.lessonRepository = lessonRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.utcClock = utcClock;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        EducationSystem francophone = ensureSystem("Système francophone");
        Cycle premierCycle = ensureCycle(francophone, "Premier cycle");
        ensureCycle(francophone, "Second cycle");

        SchoolClass sixieme = ensureSchoolClass(premierCycle, "Sixième");
        SchoolClass cinquieme = ensureSchoolClass(premierCycle, "Cinquième");

        seedClassCurriculum(sixieme, 1);
        seedClassCurriculum(cinquieme, 7);

        ensureUser("Administrateur Savoir+", "admin@savoirplus.test", "Admin1234!", UserRole.ADMIN, null);
        ensureUser("Élève Démo", "eleve@savoirplus.test", "Eleve1234!", UserRole.STUDENT, sixieme);
    }

    private void seedClassCurriculum(SchoolClass schoolClass, int baseVideoIndex) {
        Subject maths = ensureSubject(schoolClass, "Mathématiques");
        Subject francais = ensureSubject(schoolClass, "Français");
        Subject svt = ensureSubject(schoolClass, "SVT");

        Chapter mathsCh1 = ensureChapter(maths, "Nombres et calculs de base", 1);
        Chapter mathsCh2 = ensureChapter(maths, "Géométrie plane", 2);
        Chapter frCh1 = ensureChapter(francais, "Lecture et compréhension", 1);
        Chapter frCh2 = ensureChapter(francais, "Expression écrite", 2);
        Chapter svtCh1 = ensureChapter(svt, "Observation du vivant", 1);
        Chapter svtCh2 = ensureChapter(svt, "Milieux et environnement", 2);

        Instant now = utcClock.instant();
        // 5 leçons publiées + 1 brouillon par classe => 10 publiées et 2 brouillons au total
        ensureLesson(mathsCh1, 1, "Opérations sur les entiers (" + schoolClass.getName() + ")",
                480, LessonStatus.PUBLISHED, now.minus(6, ChronoUnit.DAYS), baseVideoIndex);
        ensureLesson(mathsCh2, 1, "Angles et tracés simples (" + schoolClass.getName() + ")",
                540, LessonStatus.PUBLISHED, now.minus(5, ChronoUnit.DAYS), baseVideoIndex + 1);
        ensureLesson(frCh1, 1, "Repérer l'idée principale (" + schoolClass.getName() + ")",
                420, LessonStatus.PUBLISHED, now.minus(4, ChronoUnit.DAYS), baseVideoIndex + 2);
        ensureLesson(frCh2, 1, "Construire un paragraphe clair (" + schoolClass.getName() + ")",
                510, LessonStatus.PUBLISHED, now.minus(3, ChronoUnit.DAYS), baseVideoIndex + 3);
        ensureLesson(svtCh1, 1, "Découvrir la cellule végétale (" + schoolClass.getName() + ")",
                600, LessonStatus.PUBLISHED, now.minus(2, ChronoUnit.DAYS), baseVideoIndex + 4);
        ensureLesson(svtCh2, 1, "Équilibre d'un écosystème local (" + schoolClass.getName() + ")",
                450, LessonStatus.DRAFT, null, baseVideoIndex + 5);
    }

    private EducationSystem ensureSystem(String name) {
        return systemRepository.findByName(name)
                .orElseGet(() -> systemRepository.save(new EducationSystem(name)));
    }

    private Cycle ensureCycle(EducationSystem system, String name) {
        return cycleRepository.findByEducationSystemAndName(system, name)
                .orElseGet(() -> cycleRepository.save(new Cycle(name, system)));
    }

    private SchoolClass ensureSchoolClass(Cycle cycle, String name) {
        return schoolClassRepository.findByCycleAndName(cycle, name)
                .orElseGet(() -> schoolClassRepository.save(new SchoolClass(name, cycle)));
    }

    private Subject ensureSubject(SchoolClass schoolClass, String name) {
        return subjectRepository.findBySchoolClassAndName(schoolClass, name)
                .orElseGet(() -> subjectRepository.save(new Subject(name, schoolClass)));
    }

    private Chapter ensureChapter(Subject subject, String title, int position) {
        return chapterRepository.findBySubjectAndPosition(subject, position)
                .orElseGet(() -> chapterRepository.save(new Chapter(title, position, subject)));
    }

    private void ensureLesson(
            Chapter chapter,
            int position,
            String title,
            int durationSeconds,
            LessonStatus status,
            Instant publishedAt,
            int videoNumber) {
        lessonRepository.findByChapterAndPosition(chapter, position)
                .orElseGet(() -> lessonRepository.save(new Lesson(
                        title,
                        "Contenu de démonstration PROVISOIRE pour " + title + ".",
                        chapter,
                        position,
                        VideoType.EMBED,
                        "https://exemple.org/video-" + videoNumber,
                        durationSeconds,
                        status,
                        publishedAt)));
    }

    private void ensureUser(
            String displayName, String email, String rawPassword, UserRole role, SchoolClass schoolClass) {
        if (userRepository.existsByEmailIgnoreCase(email)) {
            return;
        }
        String hash = passwordEncoder.encode(rawPassword);
        userRepository.save(new User(displayName, email, hash, role, schoolClass));
    }
}
