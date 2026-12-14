package cm.savoirplus.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import java.util.List;

/**
 * Vérifie les frontières modulaires et les couches du monolithe à chaque compilation de tests.
 */
@AnalyzeClasses(packages = "cm.savoirplus", importOptions = ImportOption.DoNotIncludeTests.class)
public class ArchitectureTest {

    private static final List<String> MODULES = List.of("comptes", "administration", "catalogue", "lecture");

    @ArchTest
    static final ArchRule coreMustNotDependOnModules =
            noClasses()
                    .that()
                    .resideInAPackage("cm.savoirplus.core..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage(
                            "cm.savoirplus.comptes..",
                            "cm.savoirplus.administration..",
                            "cm.savoirplus.catalogue..",
                            "cm.savoirplus.lecture..");

    @ArchTest
    static final ArchRule modulesMustBeIsolatedFromEachOther =
            com.tngtech.archunit.lang.CompositeArchRule.of(noModuleDependency("comptes"))
                    .and(noModuleDependency("administration"))
                    .and(noModuleDependency("catalogue"))
                    .and(noModuleDependency("lecture"));

    @ArchTest
    static final ArchRule controllersMustNotCallRepositoriesDirectly =
            noClasses()
                    .that()
                    .resideInAPackage("..controller..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAPackage("..repository..");

    @ArchTest
    static final ArchRule formsMustNeverDependOnEntities =
            noClasses()
                    .that()
                    .resideInAPackage("..form..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAPackage("..model..")
                    .allowEmptyShould(true);

    @ArchTest
    static final ArchRule controllersMustNotExposeEntitiesDirectly =
            noClasses()
                    .that()
                    .resideInAPackage("..controller..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAPackage("..model..")
                    .allowEmptyShould(true);

    private static ArchRule noModuleDependency(String moduleName) {
        String[] forbidden = MODULES.stream()
                .filter(other -> !other.equals(moduleName))
                .map(other -> "cm.savoirplus." + other + "..")
                .toArray(String[]::new);
        return noClasses()
                .that()
                .resideInAPackage("cm.savoirplus." + moduleName + "..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(forbidden)
                .allowEmptyShould(true);
    }
}
