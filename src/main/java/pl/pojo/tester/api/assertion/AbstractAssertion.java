package pl.pojo.tester.api.assertion;

import org.apache.commons.collections4.MultiValuedMap;
import org.apache.commons.collections4.multimap.ArrayListValuedHashMap;
import org.slf4j.Logger;
import pl.pojo.tester.api.ClassAndFieldPredicatePair;
import pl.pojo.tester.api.ConstructorParameters;
import pl.pojo.tester.internal.field.AbstractFieldValueChanger;
import pl.pojo.tester.internal.utils.Permutator;
import pl.pojo.tester.internal.utils.SublistFieldPermutator;
import pl.pojo.tester.internal.utils.ThoroughFieldPermutator;
import pl.pojo.tester.internal.tester.AbstractTester;
import pl.pojo.tester.internal.utils.ClassLoader;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import static pl.pojo.tester.internal.preconditions.ParameterPreconditions.checkNotBlank;
import static pl.pojo.tester.internal.preconditions.ParameterPreconditions.checkNotNull;


/**
 * This is abstract class for all assertion classes.
 * <p>
 * For more documentation, please refer <a href="http://pojo.pl">POJO-TESTER User Guide documentation</a>
 *
 * @author Piotr Joński
 * @since 0.1.0
 */
public abstract class AbstractAssertion {

    private static final String CLAZZ = "clazz";

    private static final Set<AbstractTester> DEFAULT_TESTERS;

    static {
        DEFAULT_TESTERS = new HashSet<>();
        Arrays.stream(Method.values())
              .map(Method::getTester)
              .forEach(DEFAULT_TESTERS::add);
    }

    private final MultiValuedMap<Class<?>, ConstructorParameters> constructorParameters = new ArrayListValuedHashMap<>();
    private final Map<Class<?>, Supplier<?>> instantiators = new LinkedHashMap<>();
    Set<AbstractTester> testers = new HashSet<>();
    private AbstractFieldValueChanger abstractFieldValueChanger;
    private Permutator permutator = new ThoroughFieldPermutator();
    private boolean changeFinalFields;
    private String fieldPrefix = "";
    private boolean fluentAccessors;
    private boolean allowSameHashCodeForUnequalObjects;
    private final Map<Class<?>, List<Object>> prefabs = new LinkedHashMap<>();

    /**
     * Specifies what field values changer will be used for testing.
     *
     * @param abstractFieldValueChanger field values changer
     * @return itself
     * @see AbstractFieldValueChanger
     */
    public AbstractAssertion using(final AbstractFieldValueChanger abstractFieldValueChanger) {
        checkNotNull("abstractFieldValueChanger", abstractFieldValueChanger);

        this.abstractFieldValueChanger = abstractFieldValueChanger;
        return this;
    }

    /**
     * Specifies generation of O(2^N) test objects for N fields. A class with more than
     * {@link pl.pojo.tester.internal.utils.ThoroughFieldPermutator#MAX_FIELDS} fields, including a
     * nested one, uses the linear strategy instead. A warning names that class.
     *
     * @return itself
     */
    public AbstractAssertion thoroughly() {
        this.permutator = new ThoroughFieldPermutator();
        return this;
    }

    /**
     * Specifies generation of O(N) test objects for N fields.
     *
     * @return itself
     */
    public AbstractAssertion quickly() {
        this.permutator = new SublistFieldPermutator();
        return this;
    }

    /**
     * Also assigns new values to {@code final} fields when proving that {@code equals},
     * {@code hashCode} and {@code toString} see them. Off by default: those fields keep the
     * value they were constructed with. Turn this on only when the class under test has to be
     * checked through a final field and the JDK can still change it.
     *
     * @return itself
     */
    public AbstractAssertion changingFinalFields() {
        this.changeFinalFields = true;
        return this;
    }

    /**
     * Strips a prefix from field names before matching getters and setters.
     * {@code withFieldPrefix("m")} maps {@code mName} to {@code getName}.
     * {@code withFieldPrefix("m_")} maps {@code m_name} to {@code getName}.
     * A field that does not start with the prefix is matched as written.
     *
     * @param prefix prefix used on fields, never blank
     * @return itself
     */
    public AbstractAssertion withFieldPrefix(final String prefix) {
        checkNotBlank("prefix", prefix);
        this.fieldPrefix = prefix;
        return this;
    }

    /**
     * Also accepts a getter or setter whose name is the field name.
     * That is the shape of Lombok {@code @Accessors(fluent = true)}.
     * Off by default, so a method that happens to share a field's name is not a getter.
     *
     * @return itself
     */
    public AbstractAssertion usingFluentAccessors() {
        this.fluentAccessors = true;
        return this;
    }

    /**
     * Skips the check that unequal objects have different hash codes.
     * {@link Object#hashCode()} does not require that. Off by default, because
     * a collision here usually means a field was left out of {@code hashCode}.
     *
     * @return itself
     */
    public AbstractAssertion allowingSameHashCodeForUnequalObjects() {
        this.allowSameHashCodeForUnequalObjects = true;
        return this;
    }

    /**
     * Two instances of a type the generator cannot build. Recursive fields and abstract fields use them as the two
     * states. {@code create} still builds the class under test.
     *
     * @param type  the field type
     * @param first one value
     * @param second a different value
     * @return itself
     */
    public AbstractAssertion withPrefab(final Class<?> type, final Object first, final Object second) {
        checkNotNull("type", type);
        final List<Object> values = new ArrayList<>(2);
        values.add(first);
        values.add(second);
        this.prefabs.put(type, values);
        return this;
    }

    /**
     * Specifies what tests will be performed.
     *
     * @param methods methods to test
     * @return itself
     * @see Method
     */
    public AbstractAssertion testing(final Method... methods) {
        checkNotNull("methods", methods);

        Arrays.asList(methods)
              .forEach(this::testing);
        return this;
    }

    /**
     * Specifies what test will be performed.
     *
     * @param method method to test
     * @return itself
     * @see Method
     */
    public AbstractAssertion testing(final Method method) {
        checkNotNull("method", method);

        final AbstractTester tester = method.getTester();
        this.testers.add(tester);
        return this;
    }

    /**
     * Performs specified tests on classes using declared field value changer.
     *
     * @see Method
     * @see AbstractFieldValueChanger
     */
    public void areWellImplemented() {
        if (testers.isEmpty()) {
            testers = DEFAULT_TESTERS;
        }
        if (abstractFieldValueChanger != null) {
            testers.forEach(tester -> tester.setFieldValuesChanger(abstractFieldValueChanger));
        }

        testers.forEach(tester -> tester.setPermutator(permutator));
        testers.forEach(tester -> tester.setUserDefinedConstructors(constructorParameters));
        testers.forEach(tester -> tester.setChangeFinalFields(changeFinalFields));
        testers.forEach(tester -> tester.setFieldPrefix(fieldPrefix));
        testers.forEach(tester -> tester.setFluentAccessors(fluentAccessors));
        testers.forEach(tester -> tester.setAllowSameHashCodeForUnequalObjects(allowSameHashCodeForUnequalObjects));
        testers.forEach(tester -> tester.setPrefabs(prefabs));
        testers.forEach(tester -> tester.setUserDefinedInstantiators(instantiators));

        runAssertions();
    }

    /**
     * Indicates, that class should be constructed using given constructor parameters. Constructor will be selected
     * based on constructor parameter's types.
     *
     * @param qualifiedClassName        class to instantiate
     * @param constructorParameters     constructor parameters
     * @param constructorParameterTypes constructor parameter's types
     * @return itself
     * @see ConstructorParameters
     */
    public AbstractAssertion create(final String qualifiedClassName,
                                    final Object[] constructorParameters,
                                    final Class<?>[] constructorParameterTypes) {
        checkNotBlank("qualifiedClassName", qualifiedClassName);

        final ConstructorParameters constructorParameter = new ConstructorParameters(constructorParameters,
                                                                                     constructorParameterTypes);
        return create(qualifiedClassName, constructorParameter);
    }

    /**
     * Indicates, that class should be constructed using given constructor parameters. Constructor will be selected
     * based on constructor parameter's types.
     *
     * @param qualifiedClassName    class to instantiate
     * @param constructorParameters constructor parameters
     * @return itself
     * @see ConstructorParameters
     */
    public AbstractAssertion create(final String qualifiedClassName,
                                    final ConstructorParameters constructorParameters) {
        checkNotBlank("qualifiedClassName", qualifiedClassName);
        checkNotNull("constructorParameters", constructorParameters);

        final Class<?> clazz = ClassLoader.loadClass(qualifiedClassName);
        this.constructorParameters.put(clazz, constructorParameters);
        return this;
    }

    /**
     * Indicates, that class should be constructed using given constructor parameters. Constructor will be selected
     * based on constructor parameter's types.
     *
     * @param clazz                     class to instantiate
     * @param constructorParameters     constructor parameters
     * @param constructorParameterTypes constructor parameter's types
     * @return itself
     * @see ConstructorParameters
     */
    public AbstractAssertion create(final Class<?> clazz,
                                    final Object[] constructorParameters,
                                    final Class<?>[] constructorParameterTypes) {
        checkNotNull(CLAZZ, clazz);

        final ConstructorParameters constructorParameter = new ConstructorParameters(constructorParameters,
                                                                                     constructorParameterTypes);
        return create(clazz, constructorParameter);
    }


    /**
     * Indicates, that class should be constructed using given constructor parameters. Constructor will be selected
     * based on constructor parameter's types.
     *
     * @param clazz                 class to instantiate
     * @param constructorParameters constructor parameters
     * @return itself
     * @see ConstructorParameters
     */
    public AbstractAssertion create(final Class<?> clazz, final ConstructorParameters constructorParameters) {
        checkNotNull(CLAZZ, clazz);
        checkNotNull("constructorParameters", constructorParameters);

        this.constructorParameters.put(clazz, constructorParameters);
        return this;
    }

    /**
     * Instantiates {@code clazz} with {@code supplier} instead of the built-in instantiators.
     * The supplier must return a new instance on every call. Use this for builders and for
     * constructors that reject the values the library would otherwise generate.
     *
     * @param clazz    class to instantiate
     * @param supplier creates instances of {@code clazz}
     * @return itself
     */
    public AbstractAssertion create(final Class<?> clazz, final Supplier<?> supplier) {
        checkNotNull(CLAZZ, clazz);
        checkNotNull("supplier", supplier);

        this.instantiators.put(clazz, supplier);
        return this;
    }

    protected abstract void runAssertions();

    protected void logTestersAndClasses(final Logger logger,
                                        final ClassAndFieldPredicatePair... classAndFieldPredicatePairs) {
        if (logger.isDebugEnabled()) {
            final String classes = Arrays.stream(classAndFieldPredicatePairs)
                                         .map(ClassAndFieldPredicatePair::toString)
                                         .collect(Collectors.joining(", ", "[", "]"));

            logger.debug("Running {} testers on {} classes", testers.size(), classAndFieldPredicatePairs.length);
            logger.debug("Testers: {}", testers);
            logger.debug("Classes: {}", classes);
        }
    }
}
