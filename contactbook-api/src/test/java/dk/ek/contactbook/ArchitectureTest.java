package dk.ek.contactbook;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import jakarta.persistence.Entity;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

/**
 * Tjekker arkitekturreglerne ved hvert build.
 * En ny feature-pakke (fx "calendar") bliver tjekket automatisk.
 */
@AnalyzeClasses(packages = ArchitectureTest.ROOT, importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    static final String ROOT = "dk.ek.contactbook";

    // Regel 1: en feature viser kun sin kontrakt til resten af appen
    @ArchTest
    static final ArchRule featuresOnlyExposeTheirContract =
            classes().that().resideInAPackage(ROOT + "..")
                    .and().resideOutsideOfPackages(ROOT, ROOT + ".common..")
                    .and().arePublic()
                    .and().areTopLevelClasses()
                    .should().haveSimpleNameEndingWith("Api")
                    .orShould().haveSimpleNameEndingWith("Info")
                    .orShould().haveSimpleNameEndingWith("Event")
                    .orShould().haveSimpleNameEndingWith("Exception")
                    .because("andre features må kun bruge en features *Api, *Info, *Event og *Exception. "
                            + "Gør alle andre klasser package-private (ingen 'public')")
                    .allowEmptyShould(true);

    // Regel 2: entities deles ikke mellem features
    @ArchTest
    static final ArchRule entitiesArePackagePrivate =
            classes().that().areAnnotatedWith(Entity.class)
                    .should().notBePublic()
                    .because("andre features skal referere til en entity via dens id, ikke dens type");

    // Regel 3: ingen cykliske afhængigheder mellem features
    @ArchTest
    static final ArchRule noCyclesBetweenFeatures =
            slices().matching(ROOT + ".(*)..")
                    .should().beFreeOfCycles();

    // Regel 4: common kender ingen features
    @ArchTest
    static final ArchRule commonDependsOnNoFeature =
            classes().that().resideInAPackage(ROOT + ".common..")
                    .should().onlyDependOnClassesThat()
                    .resideInAnyPackage(ROOT + ".common..", "java..", "jakarta..", "org.springframework..")
                    .allowEmptyShould(true);
}
