package pl.pojo.tester.internal.tester;

import pl.pojo.tester.api.ClassAndFieldPredicatePair;
import pl.pojo.tester.internal.assertion.AbstractAssertionError;
import pl.pojo.tester.internal.field.AbstractFieldValueChanger;

import java.util.List;

/**
 * Opt-in. Checks that {@code compareTo} agrees with {@code equals}, that the sign is symmetric,
 * and that a null argument throws. A class that is not {@code Comparable} is skipped.
 */
public class CompareToTester extends AbstractTester {

    public CompareToTester() {
        super();
    }

    public CompareToTester(final AbstractFieldValueChanger abstractFieldValueChanger) {
        super(abstractFieldValueChanger);
    }

    @Override
    public void test(final ClassAndFieldPredicatePair baseClassAndFieldPredicatePair,
                     final ClassAndFieldPredicatePair... classAndFieldPredicatePairs) {
        final Class<?> testedClass = baseClassAndFieldPredicatePair.getClazz();
        if (!Comparable.class.isAssignableFrom(testedClass)) {
            return;
        }
        final Object instance = objectGenerator.createNewInstance(testedClass);
        final List<Object> others = objectGenerator.generateDifferentObjects(baseClassAndFieldPredicatePair,
                                                                             classAndFieldPredicatePairs);
        shouldAgreeWithEquals(instance, others);
        shouldBeSignSymmetric(instance, others);
        shouldThrowOnNull(instance);
    }

    private void shouldAgreeWithEquals(final Object instance, final List<Object> others) {
        for (final Object other : others) {
            final boolean equal = instance.equals(other);
            final int comparison = compare(instance, other);
            if (equal != (comparison == 0)) {
                throw new CompareToDisagreesWithEqualsAssertionError(instance.getClass(), instance, other);
            }
        }
    }

    private void shouldBeSignSymmetric(final Object instance, final List<Object> others) {
        for (final Object other : others) {
            final int forward = compare(instance, other);
            final int backward = compare(other, instance);
            if (Integer.signum(forward) != -Integer.signum(backward)) {
                throw new CompareToSignAssertionError(instance.getClass(), instance, other);
            }
        }
    }

    private void shouldThrowOnNull(final Object instance) {
        try {
            compare(instance, null);
            throw new CompareToNullAssertionError(instance.getClass());
        } catch (final NullPointerException expected) {
            // compareTo(null) is required to throw
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private int compare(final Object left, final Object right) {
        return ((Comparable) left).compareTo(right);
    }

    private static class CompareToDisagreesWithEqualsAssertionError extends AbstractAssertionError {
        private final Object left;
        private final Object right;

        CompareToDisagreesWithEqualsAssertionError(final Class<?> testedClass, final Object left, final Object right) {
            super(testedClass);
            this.left = left;
            this.right = right;
        }

        @Override
        protected String getErrorPrefix() {
            return "compareTo disagrees with equals";
        }

        @Override
        protected String getDetailedMessage() {
            return "compareTo should return 0 exactly when equals returns true.\n"
                    + "left:  " + left + "\n"
                    + "right: " + right;
        }
    }

    private static class CompareToSignAssertionError extends AbstractAssertionError {
        private final Object left;
        private final Object right;

        CompareToSignAssertionError(final Class<?> testedClass, final Object left, final Object right) {
            super(testedClass);
            this.left = left;
            this.right = right;
        }

        @Override
        protected String getErrorPrefix() {
            return "compareTo sign is not symmetric";
        }

        @Override
        protected String getDetailedMessage() {
            return "sign(a.compareTo(b)) should be the opposite of sign(b.compareTo(a)).\n"
                    + "left:  " + left + "\n"
                    + "right: " + right;
        }
    }

    private static class CompareToNullAssertionError extends AbstractAssertionError {
        CompareToNullAssertionError(final Class<?> testedClass) {
            super(testedClass);
        }

        @Override
        protected String getErrorPrefix() {
            return "compareTo(null) did not throw";
        }

        @Override
        protected String getDetailedMessage() {
            return "compareTo(null) should throw NullPointerException.";
        }
    }
}
