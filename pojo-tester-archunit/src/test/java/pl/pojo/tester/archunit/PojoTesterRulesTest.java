package pl.pojo.tester.archunit;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static pl.pojo.tester.archunit.PojoTesterRules.havePojoMethodsWellImplemented;

class PojoTesterRulesTest {

    @Test
    void a_well_implemented_class_passes() {
        final JavaClasses classes = new ClassFileImporter().importClasses(GoodOrder.class);

        final ArchRule rule = classes().that().resideInAPackage("..archunit..").should(havePojoMethodsWellImplemented());

        rule.check(classes);
    }

    @Test
    void a_class_without_equals_fails() {
        final JavaClasses classes = new ClassFileImporter().importClasses(BareOrder.class);
        final ArchRule rule = classes().that().resideInAPackage("..archunit..").should(havePojoMethodsWellImplemented());

        assertThatThrownBy(() -> rule.check(classes)).isInstanceOf(AssertionError.class);
    }

    @Test
    void an_interface_is_skipped() {
        final JavaClasses classes = new ClassFileImporter().importClasses(OrderMarker.class);

        classes().should(havePojoMethodsWellImplemented()).check(classes);
    }

    public static class GoodOrder {
        private String id;

        public String getId() {
            return id;
        }

        public void setId(final String id) {
            this.id = id;
        }

        @Override
        public boolean equals(final Object other) {
            if (this == other) {
                return true;
            }
            if (other == null || getClass() != other.getClass()) {
                return false;
            }
            final GoodOrder order = (GoodOrder) other;
            return id == null ? order.id == null : id.equals(order.id);
        }

        @Override
        public int hashCode() {
            return id == null ? 0 : id.hashCode();
        }

        @Override
        public String toString() {
            return "id=" + id;
        }
    }

    public static class BareOrder {
        private String id;
    }

    public interface OrderMarker {
    }
}
