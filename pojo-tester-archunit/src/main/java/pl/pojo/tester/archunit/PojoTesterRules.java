package pl.pojo.tester.archunit;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import pl.pojo.tester.api.assertion.Assertions;

/**
 * ArchUnit condition that runs pojo-tester. The core jar does not depend on ArchUnit.
 * <p>
 * A typical rule is
 * {@code classes().that().resideInAPackage("..domain..").should(havePojoMethodsWellImplemented())}.
 * Interfaces, annotations, enums and abstract classes are skipped.
 */
public final class PojoTesterRules {

    private PojoTesterRules() {
    }

    public static ArchCondition<JavaClass> havePojoMethodsWellImplemented() {
        return new ArchCondition<JavaClass>("be well implemented") {
            @Override
            public void check(final JavaClass item, final ConditionEvents events) {
                if (item.isInterface() || item.isEnum() || item.isAnnotation() || item.isAnonymousClass()
                        || item.getModifiers().contains(com.tngtech.archunit.core.domain.JavaModifier.ABSTRACT)) {
                    return;
                }
                try {
                    Assertions.assertPojoMethodsFor(item.reflect()).areWellImplemented();
                } catch (final RuntimeException failure) {
                    events.add(SimpleConditionEvent.violated(item, item.getName() + " " + failure.getMessage()));
                }
            }
        };
    }
}
