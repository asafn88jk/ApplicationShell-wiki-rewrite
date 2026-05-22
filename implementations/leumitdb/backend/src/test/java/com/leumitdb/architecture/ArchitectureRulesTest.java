package com.leumitdb.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@AnalyzeClasses(packages = "com.leumitdb")
class ArchitectureRulesTest {

  @ArchTest
  static final ArchRule core_domain_must_not_depend_on_generated_api_adapters = noClasses()
      .that()
      .resideInAnyPackage(
          "com.leumitdb.catalog..",
          "com.leumitdb.vdb..",
          "com.leumitdb.calcite..",
          "com.leumitdb.avatica..",
          "com.leumitdb.crypto..",
          "com.leumitdb.ibmi..",
          "com.leumitdb.operations..",
          "com.leumitdb.commands..")
      .should()
      .dependOnClassesThat()
      .resideInAPackage("com.leumitdb.api..");

  @ArchTest
  static final ArchRule repositories_must_not_depend_on_web_layer = noClasses()
      .that()
      .haveSimpleNameEndingWith("Repository")
      .should()
      .dependOnClassesThat()
      .resideInAnyPackage("org.springframework.web..", "org.springframework.security.web..");

  @ArchTest
  static final ArchRule services_must_not_be_web_controllers = noClasses()
      .that()
      .haveSimpleNameEndingWith("Service")
      .should()
      .beAnnotatedWith(RestController.class);

  @ArchTest
  static final ArchRule rest_controllers_must_be_named_controllers = classes()
      .that()
      .areAnnotatedWith(RestController.class)
      .should()
      .haveSimpleNameEndingWith("Controller");


  @ArchTest
  static final ArchRule semantic_shell_must_not_use_relational_canonical_state = noClasses()
      .that()
      .resideOutsideOfPackages(
          "com.leumitdb.ibmi.jdbc..",
          "com.leumitdb.ibmi.query..",
          "com.leumitdb.calcite.runtime..")
      .should()
      .dependOnClassesThat()
      .resideInAnyPackage(
          "org.springframework.jdbc..",
          "org.springframework.data.jpa..",
          "jakarta.persistence..",
          "org.flywaydb..");

  @ArchTest
  static final ArchRule backend_mutations_must_enter_through_command_controller = methods()
      .that()
      .areAnnotatedWith(PostMapping.class)
      .or().areAnnotatedWith(PutMapping.class)
      .or().areAnnotatedWith(PatchMapping.class)
      .or().areAnnotatedWith(DeleteMapping.class)
      .should()
      .beDeclaredInClassesThat()
      .haveFullyQualifiedName("com.leumitdb.commands.CommandController");

  @ArchTest
  static final ArchRule command_handlers_must_declare_semantic_validation_plan = classes()
      .that()
      .implement("com.leumitdb.commands.LeumitDbCommandHandler")
      .should()
      .implement("com.leumitdb.commands.SemanticApplyCommandHandler");

  @ArchTest
  static void rest_controller_advice_must_be_named_as_api_advice(JavaClasses classes) {
    List<String> violations = classes.stream()
        .filter(javaClass -> javaClass.isAnnotatedWith(RestControllerAdvice.class))
        .map(javaClass -> javaClass.getPackageName() + "." + javaClass.getSimpleName())
        .filter(className -> !className.endsWith("ExceptionHandler") && !className.endsWith("ExceptionAdapter"))
        .sorted()
        .toList();

    assertTrue(violations.isEmpty(), () -> "@RestControllerAdvice classes must end with ExceptionHandler or ExceptionAdapter: " + violations);
  }
}
