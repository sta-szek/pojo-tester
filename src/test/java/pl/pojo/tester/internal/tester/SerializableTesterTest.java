package pl.pojo.tester.internal.tester;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.junit.jupiter.api.Test;
import pl.pojo.tester.api.assertion.Assertions;
import pl.pojo.tester.api.assertion.Method;
import pl.pojo.tester.internal.assertion.AbstractAssertionError;
import pl.pojo.tester.internal.assertion.serializable.SerializableAssertionError;

import java.io.Serializable;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

class SerializableTesterTest {

    @Test
    void Should_Round_Trip_A_Serializable_Class() {
        final Throwable result = catchThrowable(() -> new SerializableTester().test(GoodSerializable.class));

        assertThat(result).isNull();
    }

    @Test
    void Should_Skip_A_Class_That_Is_Not_Serializable() {
        final Throwable result = catchThrowable(() -> new SerializableTester().test(NotSerializable.class));

        assertThat(result).isNull();
    }

    @Test
    void Should_Fail_When_The_Restored_Instance_Is_Not_Equal() {
        final Throwable result = catchThrowable(() -> new SerializableTester().test(IdentityEquals.class));

        assertThat(result).isInstanceOf(AbstractAssertionError.class)
                          .hasMessageContaining("should be equal to");
    }

    @Test
    void Should_Fail_When_A_Field_Cannot_Be_Written() {
        final Throwable result = catchThrowable(() -> new SerializableTester().test(HoldsAHandle.class));

        assertThat(result).isInstanceOf(SerializableAssertionError.class);
        assertThat(result.getMessage()).contains("Could not write the instance");
    }

    @Test
    void Should_Reject_A_Null_Instance() {
        final Throwable result = catchThrowable(() -> new pl.pojo.tester.internal.assertion.serializable.SerializableAssertions(null).readBack());

        assertThat(result).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void Should_Accept_A_Field_Value_Changer() {
        final Throwable result = catchThrowable(() -> new SerializableTester(pl.pojo.tester.internal.field.DefaultFieldValueChanger.INSTANCE)
                .test(GoodSerializable.class));

        assertThat(result).isNull();
    }

    @Test
    void Should_Stay_Off_Unless_Asked() {
        final Throwable result = catchThrowable(() -> Assertions.assertPojoMethodsFor(NotSerializable.class)
                                                                .areWellImplemented());

        assertThat(result).isNull();
    }

    @Test
    void Should_Fail_When_The_Restored_Hash_Code_Differs() {
        final Throwable result = catchThrowable(() -> new SerializableTester().test(IdentityHashCode.class));

        assertThat(result).isInstanceOf(AbstractAssertionError.class)
                          .hasMessageContaining("hashCode");
    }

    @Test
    void Should_Run_When_Asked() {
        final Throwable result = catchThrowable(() -> Assertions.assertPojoMethodsFor(IdentityEquals.class)
                                                                .testing(Method.SERIALIZABLE)
                                                                .areWellImplemented());

        assertThat(result).isInstanceOf(AbstractAssertionError.class)
                          .hasMessageContaining("should be equal to");
    }

    @Test
    void Should_Fail_Hash_Code_When_Asked() {
        final Throwable result = catchThrowable(() -> Assertions.assertPojoMethodsFor(IdentityHashCode.class)
                                                                .testing(Method.SERIALIZABLE)
                                                                .areWellImplemented());

        assertThat(result).isInstanceOf(AbstractAssertionError.class)
                          .hasMessageContaining("hashCode");
    }

    public static final class GoodSerializable implements Serializable {
        private static final long serialVersionUID = 1L;
        private final String name;

        public GoodSerializable() {
            this("Ada");
        }

        public GoodSerializable(final String name) {
            this.name = name;
        }

        @Override
        public boolean equals(final Object other) {
            if (this == other) {
                return true;
            }
            if (other == null || getClass() != other.getClass()) {
                return false;
            }
            return new EqualsBuilder().append(name, ((GoodSerializable) other).name)
                                      .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder().append(name)
                                        .toHashCode();
        }
    }

    public static final class NotSerializable {
        private String name;

        public NotSerializable() {
            this.name = "Ada";
        }

        public String getName() {
            return name;
        }

        public void setName(final String name) {
            this.name = name;
        }

        @Override
        public boolean equals(final Object other) {
            if (this == other) {
                return true;
            }
            if (other == null || getClass() != other.getClass()) {
                return false;
            }
            return new EqualsBuilder().append(name, ((NotSerializable) other).name)
                                      .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder().append(name)
                                        .toHashCode();
        }

        @Override
        public String toString() {
            return "name=" + name;
        }
    }

    public static final class IdentityEquals implements Serializable {
        private static final long serialVersionUID = 1L;

        public IdentityEquals() {
            // Public so the library can construct it. Identity equality is the point of this fixture.
        }

        @Override
        public boolean equals(final Object other) {
            return this == other;
        }

        @Override
        public int hashCode() {
            return 1;
        }
    }

    public static final class IdentityHashCode implements Serializable {
        private static final long serialVersionUID = 1L;
        private final String name;

        public IdentityHashCode() {
            this("Ada");
        }

        public IdentityHashCode(final String name) {
            this.name = name;
        }

        @Override
        public boolean equals(final Object other) {
            if (this == other) {
                return true;
            }
            if (other == null || getClass() != other.getClass()) {
                return false;
            }
            final String otherName = ((IdentityHashCode) other).name;
            return name == null ? otherName == null : name.equals(otherName);
        }

        @Override
        public int hashCode() {
            return System.identityHashCode(this);
        }
    }

    public static final class HoldsAHandle implements Serializable {
        private static final long serialVersionUID = 1L;
        private final Object handle;

        public HoldsAHandle() {
            this.handle = new Object();
        }

        @Override
        public boolean equals(final Object other) {
            return other instanceof HoldsAHandle;
        }

        @Override
        public int hashCode() {
            return 1;
        }
    }
}
