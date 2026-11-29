package com.amineomrani.playlist.architecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * Enforces the hexagonal dependency rules at build time.
 * If someone imports a JPA entity into the domain, the build fails.
 */
@AnalyzeClasses(
        packages = "com.amineomrani.playlist",
        importOptions = ImportOption.DoNotIncludeTests.class)
class HexagonalArchitectureTest {

    private static final String DOMAIN = "..domain..";
    private static final String APPLICATION = "..application..";
    private static final String ADAPTER = "..adapter..";
    private static final String ADAPTER_IN = "..adapter.in..";
    private static final String ADAPTER_OUT = "..adapter.out..";
    private static final String CONFIG = "..config..";

    @ArchTest
    static final ArchRule domain_must_be_framework_free =
            noClasses().that().resideInAPackage(DOMAIN)
                    .should().dependOnClassesThat().resideInAnyPackage(
                            "org.springframework..",
                            "jakarta.persistence..",
                            "jakarta.validation..",
                            "com.fasterxml.jackson..",
                            "tools.jackson..")
                    .because("the domain must stay pure Java")
                    .allowEmptyShould(true);

    @ArchTest
    static final ArchRule application_must_not_use_web_or_persistence =
            noClasses().that().resideInAPackage(APPLICATION)
                    .should().dependOnClassesThat().resideInAnyPackage(
                            "org.springframework.web..",
                            "jakarta.persistence..",
                            "org.springframework.data..")
                    .because("web and persistence are adapter concerns")
                    .allowEmptyShould(true);

    @ArchTest
    static final ArchRule inbound_adapters_must_not_depend_on_outbound_adapters =
            noClasses().that().resideInAPackage(ADAPTER_IN)
                    .should().dependOnClassesThat().resideInAPackage(ADAPTER_OUT)
                    .because("a controller must go through a use case, never call a repository directly")
                    .allowEmptyShould(true);

    @ArchTest
    static final ArchRule outbound_adapters_must_not_depend_on_inbound_adapters =
            noClasses().that().resideInAPackage(ADAPTER_OUT)
                    .should().dependOnClassesThat().resideInAPackage(ADAPTER_IN)
                    .allowEmptyShould(true);

    @ArchTest
    static final ArchRule domain_must_not_depend_on_outer_layers =
            noClasses().that().resideInAPackage(DOMAIN)
                    .should().dependOnClassesThat().resideInAnyPackage(APPLICATION, ADAPTER, CONFIG)
                    .because("dependencies point inwards, towards the domain")
                    .allowEmptyShould(true);

    @ArchTest
    static final ArchRule application_must_not_depend_on_adapters =
            noClasses().that().resideInAPackage(APPLICATION)
                    .should().dependOnClassesThat().resideInAnyPackage(ADAPTER, CONFIG)
                    .because("the application talks to the outside world only through ports")
                    .allowEmptyShould(true);
}
