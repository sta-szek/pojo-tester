package pl.pojo.tester.api.assertion;

import org.junit.jupiter.api.Test;
import pl.pojo.tester.internal.assertion.AbstractAssertionError;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static pl.pojo.tester.api.assertion.Assertions.assertPojoMethodsFor;

class NumericFloatComparisonTest {

    @Test
    void Should_Fail_A_Class_That_Uses_Double_Equals() {
        final Throwable result = catchThrowable(() -> assertPojoMethodsFor(UsesOperator.class)
                .testing(Method.EQUALS)
                .usingNumericFloatComparison()
                .areWellImplemented());

        assertThat(result).isInstanceOf(AbstractAssertionError.class);
    }

    @Test
    void Should_Pass_A_Class_That_Uses_Double_Compare() {
        final Throwable result = catchThrowable(() -> assertPojoMethodsFor(UsesCompare.class)
                .testing(Method.EQUALS)
                .usingNumericFloatComparison()
                .areWellImplemented());

        assertThat(result).isNull();
    }

    @Test
    void Should_Keep_The_Current_Behaviour_When_Not_Asked() {
        final Throwable result = catchThrowable(() -> assertPojoMethodsFor(UsesOperator.class)
                .testing(Method.EQUALS)
                .areWellImplemented());

        assertThat(result).isNull();
    }

    static final class UsesOperator {
        private double value;

        @Override
        public boolean equals(final Object other) {
            return other instanceof UsesOperator && value == ((UsesOperator) other).value;
        }

        @Override
        public int hashCode() {
            return 1;
        }
    }

    static final class UsesCompare {
        private double value;

        @Override
        public boolean equals(final Object other) {
            return other instanceof UsesCompare && Double.compare(value, ((UsesCompare) other).value) == 0;
        }

        @Override
        public int hashCode() {
            return Double.hashCode(value);
        }
    }
}
