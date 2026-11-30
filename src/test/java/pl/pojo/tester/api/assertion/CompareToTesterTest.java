package pl.pojo.tester.api.assertion;

import org.junit.jupiter.api.Test;
import pl.pojo.tester.internal.assertion.AbstractAssertionError;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static pl.pojo.tester.api.assertion.Assertions.assertPojoMethodsFor;

class CompareToTesterTest {

    @Test
    void Should_Pass_For_A_Consistent_Comparable() {
        final Throwable result = catchThrowable(() -> assertPojoMethodsFor(Version.class)
                .testing(Method.COMPARE_TO)
                .areWellImplemented());

        assertThat(result).isNull();
    }

    @Test
    void Should_Fail_When_CompareTo_Disagrees_With_Equals() {
        final Throwable result = catchThrowable(() -> assertPojoMethodsFor(Broken.class)
                .testing(Method.COMPARE_TO)
                .areWellImplemented());

        assertThat(result).isInstanceOf(AbstractAssertionError.class);
    }

    @Test
    void Should_Skip_A_Class_That_Is_Not_Comparable() {
        final Throwable result = catchThrowable(() -> assertPojoMethodsFor(Plain.class)
                .testing(Method.COMPARE_TO)
                .areWellImplemented());

        assertThat(result).isNull();
    }

    static final class Version implements Comparable<Version> {
        private final int major;

        Version(final int major) {
            this.major = major;
        }

        @Override
        public boolean equals(final Object other) {
            return other instanceof Version && major == ((Version) other).major;
        }

        @Override
        public int hashCode() {
            return major;
        }

        @Override
        public int compareTo(final Version other) {
            return Integer.compare(major, other.major);
        }
    }

    static final class Broken implements Comparable<Broken> {
        private int value;

        @Override
        public boolean equals(final Object other) {
            return other instanceof Broken;
        }

        @Override
        public int hashCode() {
            return 1;
        }

        @Override
        public int compareTo(final Broken other) {
            return Integer.compare(value, other.value);
        }
    }

    static final class Plain {
        private final int value = 1;
    }
}
