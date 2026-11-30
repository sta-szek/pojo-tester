package pl.pojo.tester.internal.instantiator;


import org.apache.commons.collections4.MultiValuedMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.pojo.tester.api.ClassAndFieldPredicatePair;
import pl.pojo.tester.api.ConstructorParameters;
import pl.pojo.tester.internal.field.AbstractFieldValueChanger;
import pl.pojo.tester.internal.utils.FieldUtils;
import pl.pojo.tester.internal.utils.Permutator;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class ObjectGenerator {

    private static final Logger LOGGER = LoggerFactory.getLogger(ObjectGenerator.class);

    private final AbstractFieldValueChanger abstractFieldValueChanger;
    private final MultiValuedMap<Class<?>, ConstructorParameters> constructorParameters;
    private final Permutator permutator;
    private final Map<Class<?>, Supplier<?>> instantiators;
    private final Map<Class<?>, List<Object>> prefabs;
    private final boolean changeFinalFields;

    public ObjectGenerator(final AbstractFieldValueChanger abstractFieldValueChanger,
                           final MultiValuedMap<Class<?>, ConstructorParameters> constructorParameters,
                           final Permutator permutator) {
        this(abstractFieldValueChanger, constructorParameters, permutator, Collections.emptyMap(), false);
    }

    public ObjectGenerator(final AbstractFieldValueChanger abstractFieldValueChanger,
                           final MultiValuedMap<Class<?>, ConstructorParameters> constructorParameters,
                           final Permutator permutator,
                           final boolean changeFinalFields) {
        this(abstractFieldValueChanger, constructorParameters, permutator, Collections.emptyMap(), changeFinalFields);
    }

    public ObjectGenerator(final AbstractFieldValueChanger abstractFieldValueChanger,
                           final MultiValuedMap<Class<?>, ConstructorParameters> constructorParameters,
                           final Permutator permutator,
                           final Map<Class<?>, Supplier<?>> instantiators) {
        this(abstractFieldValueChanger, constructorParameters, permutator, instantiators, false);
    }

    public ObjectGenerator(final AbstractFieldValueChanger abstractFieldValueChanger,
                           final MultiValuedMap<Class<?>, ConstructorParameters> constructorParameters,
                           final Permutator permutator,
                           final Map<Class<?>, Supplier<?>> instantiators,
                           final boolean changeFinalFields) {
        this.abstractFieldValueChanger = abstractFieldValueChanger;
        this.constructorParameters = constructorParameters;
        this.permutator = permutator;
        this.instantiators = instantiators == null ? Collections.emptyMap() : instantiators;
        this.prefabs = Collections.emptyMap();
        this.changeFinalFields = changeFinalFields;
    }

    public ObjectGenerator(final AbstractFieldValueChanger abstractFieldValueChanger,
                           final MultiValuedMap<Class<?>, ConstructorParameters> constructorParameters,
                           final Permutator permutator,
                           final Map<Class<?>, Supplier<?>> instantiators,
                           final boolean changeFinalFields,
                           final Map<Class<?>, List<Object>> prefabs) {
        this.abstractFieldValueChanger = abstractFieldValueChanger;
        this.constructorParameters = constructorParameters;
        this.permutator = permutator;
        this.instantiators = instantiators == null ? Collections.emptyMap() : instantiators;
        this.prefabs = prefabs == null ? Collections.emptyMap() : prefabs;
        this.changeFinalFields = changeFinalFields;
    }

    public Object createNewInstance(final Class<?> clazz) {
        if (InstantiatorSuppliers.isActive()) {
            return newInstance(clazz);
        }
        return InstantiatorSuppliers.call(instantiators, () -> newInstance(clazz));
    }

    private Object newInstance(final Class<?> clazz) {
        return Instantiable.instantiate(clazz, constructorParameters);
    }

    public Object generateSameInstance(final Object object) {
        Object newInstance = createNewInstance(object.getClass());
        if (!object.equals(newInstance)) {
            newInstance = makeThemEqual(object, newInstance);
        }
        return newInstance;
    }

    public List<Object> generateDifferentObjects(final ClassAndFieldPredicatePair baseClassAndFieldPredicatePair,
                                                 final ClassAndFieldPredicatePair... classAndFieldPredicatePairs) {
        return generateDifferentObjects(0,
                                        new HashMap<>(),
                                        baseClassAndFieldPredicatePair,
                                        classAndFieldPredicatePairs);
    }

    private List<Object> generateDifferentObjects(final int level,
                                                  final Map<Class<?>, List<Object>> dejaVu,
                                                  final ClassAndFieldPredicatePair baseClassAndFieldPredicatePair,
                                                  final ClassAndFieldPredicatePair... classAndFieldPredicatePairs) {
        final Map<Class<?>, Predicate<String>> userDefinedClassAndFieldPredicatePairsMap = convertToMap(
                classAndFieldPredicatePairs);

        final Class baseClass = baseClassAndFieldPredicatePair.getClazz();
        final Predicate<String> baseClassFieldPredicate = baseClassAndFieldPredicatePair.getFieldsPredicate();

        final List<Field> baseClassFieldsToChange = fieldsToChange(baseClass, baseClassFieldPredicate);
        userDefinedClassAndFieldPredicatePairsMap.put(baseClass, baseClassFieldPredicate);

        final Map<Class<?>, List<Field>> userDefinedClassAndFieldToChangePairsMap = convertToClassAndFieldsToChange(
                userDefinedClassAndFieldPredicatePairsMap);

        final List<List<Field>> baseObjectFieldsPermutations = permutator.permute(baseClassFieldsToChange);

        final Object baseObject = createNewInstance(baseClass);
        final LinkedList<Object> result = new LinkedList<>();
        result.add(baseObject);
        logWithLevel(level, "Start of generating different objects for base class {}. " +
                             "Base object is {} -- others will be cloned from this one",
                     baseClassAndFieldPredicatePair,
                     baseObject);

        for (final List<Field> eachBaseObjectFieldsPermutation : baseObjectFieldsPermutations) {
            final Object baseObjectCopy = generateSameInstance(baseObject);

            final Map<Field, List<Object>> nestedObjectsThatAreWaitingForSetInBaseObjectCopy = new HashMap<>();
            List<Object> partialResult = new ArrayList<>();

            for (final Field permutationField : eachBaseObjectFieldsPermutation) {
                final Class<?> permutationFieldType = permutationField.getType();

                final List<Field> nestedFieldsToChangeInFieldType = userDefinedClassAndFieldToChangePairsMap.get(
                        permutationFieldType);

                if (nestedFieldsToChangeInFieldType == null || permutationFieldType.equals(baseClass)) {
                    setNewValue(baseObjectCopy, permutationField);
                } else {
                    final List<Object> nestedObjectsOfFieldType = generateNestedObjects(level,
                                                                                        dejaVu,
                                                                                        permutationFieldType,
                                                                                        userDefinedClassAndFieldPredicatePairsMap,
                                                                                        classAndFieldPredicatePairs);
                    nestedObjectsThatAreWaitingForSetInBaseObjectCopy.put(permutationField, nestedObjectsOfFieldType);
                }
            }

            partialResult.add(baseObjectCopy);
            for (final Map.Entry<Field, List<Object>> nestedObjectsToSet : nestedObjectsThatAreWaitingForSetInBaseObjectCopy
                    .entrySet()) {
                partialResult = createCopiesAndFillThem(partialResult, nestedObjectsToSet);
            }
            result.addAll(partialResult);
        }
        logWithLevel(level,
                     "End of generating different objects (size={}) for base class {} ",
                     result.size(),
                     baseClassAndFieldPredicatePair);
        return result;
    }

    private void setNewValue(final Object baseObjectCopy, final Field permutationField) {
        final List<Object> prefab = prefabs.get(permutationField.getType());
        if (prefab != null && !prefab.isEmpty()) {
            final Object current = FieldUtils.getValue(baseObjectCopy, permutationField);
            final Object next = Objects.deepEquals(current, prefab.get(0)) && prefab.size() > 1
                    ? prefab.get(1)
                    : prefab.get(0);
            FieldUtils.setValue(baseObjectCopy, permutationField, next);
            return;
        }
        Object newFieldTypeInstance = createNewInstance(permutationField.getType());
        final Object current = FieldUtils.getValue(baseObjectCopy, permutationField);
        if (indistinguishable(current, newFieldTypeInstance)) {
            Object increased = null;
            try {
                increased = abstractFieldValueChanger.increaseValue(newFieldTypeInstance);
            } catch (final RuntimeException incompatibleChanger) {
                increased = null;
            }
            if (increased != null && (permutationField.getType().isPrimitive()
                    || permutationField.getType().isInstance(increased))) {
                newFieldTypeInstance = increased;
            } else if (current != null) {
                newFieldTypeInstance = null;
            }
        }

        FieldUtils.setValue(baseObjectCopy, permutationField, newFieldTypeInstance);
    }

    /**
     * {@code null} and an empty collection, map or array have the same hash for
     * {@code Objects.hash} and for Apache's builders. A freshly created empty
     * container is therefore not a different value.
     */
    private static boolean indistinguishable(final Object current, final Object created) {
        return Objects.deepEquals(current, created)
                || (isEmptyContainer(current) && isEmptyContainer(created));
    }

    private static boolean isEmptyContainer(final Object value) {
        if (value == null) {
            return true;
        }
        if (value instanceof Collection) {
            return ((Collection<?>) value).isEmpty();
        }
        if (value instanceof Map) {
            return ((Map<?, ?>) value).isEmpty();
        }
        return value.getClass().isArray() && Array.getLength(value) == 0;
    }

    private List<Object> generateNestedObjects(final int level,
                                               final Map<Class<?>, List<Object>> dejaVu,
                                               final Class<?> permutationFieldType,
                                               final Map<Class<?>, Predicate<String>> userDefinedPredicates,
                                               final ClassAndFieldPredicatePair... classAndFieldPredicatePairs) {
        if (dejaVu.containsKey(permutationFieldType)) {
            final List<Object> cached = new ArrayList<>(dejaVu.get(permutationFieldType));
            logWithLevel(level,
                         "Reusing {} objects from 'dejaVu' cache for {}",
                         cached.size(),
                         permutationFieldType);
            return cached;
        }

        final Predicate<String> fieldPredicate = userDefinedPredicates.get(permutationFieldType);
        final List<Field> fieldClassFields = fieldsToChange(permutationFieldType, fieldPredicate);
        final List<Object> nestedObjectsOfFieldType;
        if (hasNestedFieldsToChange(fieldClassFields, userDefinedPredicates)) {
            final ClassAndFieldPredicatePair classAndFieldPredicatePair = new ClassAndFieldPredicatePair(
                    permutationFieldType,
                    fieldPredicate);
            nestedObjectsOfFieldType = generateDifferentObjects(level + 1,
                                                                dejaVu,
                                                                classAndFieldPredicatePair,
                                                                classAndFieldPredicatePairs);
        } else {
            nestedObjectsOfFieldType = generateDifferentObjects(permutationFieldType, fieldClassFields);
        }
        dejaVu.computeIfAbsent(permutationFieldType, clazz -> logAndPut(level, clazz, nestedObjectsOfFieldType));
        return nestedObjectsOfFieldType;
    }

    private List<Object> logAndPut(final int level, final Class<?> clazz, final List<Object> nestedObjectsOfFieldType) {
        logWithLevel(level,
                     "Caching {} different objects for {} in dejaVu cache",
                     nestedObjectsOfFieldType.size(),
                     clazz);
        return nestedObjectsOfFieldType;
    }

    private List<Object> generateDifferentObjects(final Class<?> clazz, final List<Field> fieldsToChange) {
        final List<Object> differentObjects;
        final List<List<Field>> permutationOfFields = permutator.permute(fieldsToChange);
        final Object fieldObject = createNewInstance(clazz);

        differentObjects = permutationOfFields.stream()
                                              .map(fields -> generateInstanceWithDifferentFieldValues(fieldObject,
                                                                                                      fields))
                                              .collect(Collectors.toList());
        differentObjects.add(0, fieldObject);
        return differentObjects;
    }

    private Object generateInstanceWithDifferentFieldValues(final Object baseObject, final List<Field> fieldsToChange) {
        final Object objectToChange = generateSameInstance(baseObject);
        abstractFieldValueChanger.changeFieldsValues(baseObject, objectToChange, fieldsToChange);

        return objectToChange;
    }

    private void logWithLevel(final int level, final String message, final Object... args) {
        if (LOGGER.isDebugEnabled()) {
            final StringBuilder stringBuilder = new StringBuilder();
            for (int i = 0; i < level; i++) {
                stringBuilder.append("\t");
            }
            stringBuilder.append(message);
            LOGGER.debug(stringBuilder.toString(), args);
        }
    }

    private List<Object> createCopiesAndFillThem(final List<Object> baseObjects,
                                                 final Map.Entry<Field, List<Object>> nestedObjectsToSet) {
        final List<Object> result = new ArrayList<>();
        final Field fieldToFill = nestedObjectsToSet.getKey();
        final List<Object> objectsToFillWith = nestedObjectsToSet.getValue();

        for (final Object baseObject : baseObjects) {
            final List<Object> baseObjectClones = createCopies(baseObject, objectsToFillWith.size());

            for (int i = 0; i < baseObjectClones.size(); i++) {
                final Object baseObjectClone = baseObjectClones.get(i);
                final Object valueToSet = objectsToFillWith.get(i);
                FieldUtils.setValue(baseObjectClone, fieldToFill, valueToSet);
            }
            result.addAll(baseObjectClones);
        }
        return result;
    }

    private boolean hasNestedFieldsToChange(final List<Field> fields, final Map<Class<?>, Predicate<String>> classes) {
        return fields.parallelStream()
                     .map(Field::getType)
                     .map(classes::get)
                     .anyMatch(Objects::nonNull);
    }

    private List<Object> createCopies(final Object baseObject, final int size) {
        return IntStream.range(0, size)
                        .mapToObj(each -> generateSameInstance(baseObject))
                        .collect(Collectors.toList());
    }

    private Map<Class<?>, List<Field>> convertToClassAndFieldsToChange(final Map<Class<?>, Predicate<String>> classAndFieldPredicatePairMap) {
        return classAndFieldPredicatePairMap.entrySet()
                                            .stream()
                                            .collect(Collectors.toMap(Map.Entry::getKey,
                                                                      entry -> fieldsToChange(entry.getKey(),
                                                                                               entry.getValue())));
    }

    private Map<Class<?>, Predicate<String>> convertToMap(final ClassAndFieldPredicatePair[] classAndFieldPredicatePairs) {
        return Stream.of(classAndFieldPredicatePairs)
                     .collect(Collectors.toMap(ClassAndFieldPredicatePair::getClazz,
                                               ClassAndFieldPredicatePair::getFieldsPredicate));
    }

    private Object makeThemEqual(final Object object, final Object newInstance) {
        final List<Field> allFields = getAllFields(object);
        for (final Field field : allFields) {
            final Object value = FieldUtils.getValue(object, field);
            FieldUtils.setValue(newInstance, field, value);
        }
        return newInstance;
    }

    private List<Field> fieldsToChange(final Class<?> clazz, final Predicate<String> predicate) {
        return FieldUtils.getFields(clazz, predicate)
                         .stream()
                         .filter(field -> changeFinalFields || !FieldUtils.isFinal(field))
                         .collect(Collectors.toList());
    }

    List<Field> getAllFields(final Object object) {
        final List<Field> allFields = new ArrayList<>();
        for (Class<?> type = object.getClass(); !isJdkType(type); type = type.getSuperclass()) {
            allFields.addAll(FieldUtils.getAllFields(type));
        }
        return allFields;
    }

    private static boolean isJdkType(final Class<?> type) {
        return type.getName().startsWith("java.");
    }
}
