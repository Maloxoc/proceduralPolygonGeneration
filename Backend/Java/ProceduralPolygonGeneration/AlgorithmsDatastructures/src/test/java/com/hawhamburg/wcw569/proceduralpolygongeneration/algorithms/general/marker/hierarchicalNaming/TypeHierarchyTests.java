package com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.general.marker.hierarchicalNaming;

import com.hawhamburg.wcw569.proceduralpolygongeneration.exception.IllegalHierarchyStateException;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.hierarchicalNaming.TypeHierarchy;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.hierarchicalNaming.TypePath;
import org.junit.jupiter.api.Test;

import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class TypeHierarchyTests {

    /**
     * Tests if a hierarchy is successfully created while using the strict approach
     */
    @Test
    void strictHierarchySucceeds() {
        assertEquals(
                "living.animal.bird.cardinal",
                TypePath.of(Cardinal.class).toString()
        );
    }

    /**
     * Tests if a hierarchy is successfully created while using the lenient approach
     */
    @Test
    void interruptedHierarchyCanBeIgnored() {
        assertEquals(
                "dog",
                TypePath.of(Dog.class, true).toString());

        assertEquals(
                "cat",
                TypePath.of(Cat.class, true).toString());
    }

    /**
     * Tests if a hierarchy is correctly rejected when an interruption was detected
     * That is later resumed
     */
    @Test
    void interruptedHierarchyThrowsWhenStrict() {
        assertThrows(
                IllegalHierarchyStateException.class,
                () -> TypePath.of(Dog.class));

        assertThrows(
                IllegalHierarchyStateException.class,
                () -> TypePath.of(Cat.class));
    }

    /**
     * Tests, if a hierarchy is correctly rejected when the subjected class is not annotated
     * with {@link TypeHierarchy}
     */
    @Test
    void firstClassMustBeAnnotated() {
        assertThrows(
                IllegalHierarchyStateException.class,
                () -> TypePath.of(TypeHierarchyTests.class));

        assertThrows(
                IllegalHierarchyStateException.class,
                () -> TypePath.of(String.class));

        assertThrows(
                IllegalHierarchyStateException.class,
                () -> TypePath.of(Helium.class));
    }

    /**
     * Tests, if the Objects handled by the strict and lenient approach are different
     */
    @Test
    void interruptedAndStrictCachesAreIndependent() {
        TypePath strict = TypePath.of(Cardinal.class);

        TypePath lenient = TypePath.of(Cardinal.class, true);

        assertNotSame(strict, lenient);
        assertEquals(strict, lenient);
    }

    /**
     * Tests, if the cache is returning the same instance even if called from multiple sources
     */
    @Test
    void cacheReturnsSameInstance() {
        TypePath first = TypePath.of(Calcium.class);

        for (int i = 0; i < 100; i++) {
            assertSame(first, TypePath.of(Calcium.class));
        }

        assertEquals("atom.calcium", TypePath.of(Calcium.class, true).toString());
    }

    /**
     * Positive tests for equality
     */
    @Test
    void testEquals() {
        TypePath first = TypePath.of(Calcium.class, true);
        TypePath second = TypePath.of(Calcium.class, false);

        assertEquals(first, second);
    }

    /**
     * Negative tests for equality
     */
    @Test
    void testNotEquals() {
        TypePath first = TypePath.of(Calcium.class, true);
        TypePath second = TypePath.of(Atom.class, false);
        assertNotEquals(first, second);
    }

    /**
     * Tests, if the parent chain is correct for a strict TypePath
     */
    @Test
    void parentChainIsCorrectStrict() {
        parentChainIsCorrect(false);
    }

    /**
     * Tests, if the parent chain is correct for a lenient TypePath
     */
    @Test
    void parentChainIsCorrectLenient() {
        parentChainIsCorrect(true);
    }

    /**
     * Hard coded check for correct parent chain of {@link Cardinal}
     * @param lenient if the lenient approach should be used
     */
    private static void parentChainIsCorrect(boolean lenient) {
        TypePath path = TypePath.of(Cardinal.class, lenient);

        assertEquals("cardinal", path.getName());

        path = path.getParent();
        assertEquals("bird", path.getName());
        assertSame(path, TypePath.of(Bird.class, lenient));

        path = path.getParent();
        assertSame(path, TypePath.of(Animal.class, lenient));
        assertEquals("animal", path.getName());

        path = path.getParent();
        assertSame(path, TypePath.of(Living.class, lenient));
        assertEquals("living", path.getName());

        assertNull(path.getParent());
    }

    /**
     * Checks, if the creation of a {@link TypePath} is thread safe
     */
    @Test
    void parallelExecutionNotCreatingMultipleInstances(){
        int amount = 100;

        TypePath[] paths = IntStream.range(0, amount)
                .parallel()
                .mapToObj(_ -> TypePath.of(Cardinal.class))
                .toArray(TypePath[]::new);

        do {
            TypePath reference = paths[0];
            for (int i = 0; i < amount; i++) {
                TypePath current = paths[i];
                assertSame(reference, current);
                paths[i] = current.getParent();
            }
        } while (paths[0] != null);
    }



    @TypeHierarchy("living")
    private abstract static class Living{}

    @TypeHierarchy("animal")
    private abstract static class Animal extends Living {}

    //Case: Forgot to annotate class
    private abstract static class Mammal extends Animal {}

    @TypeHierarchy("bird")
    private abstract static class Bird extends Animal {}

    @TypeHierarchy("dog")
    private static class Dog extends Mammal {}

    @TypeHierarchy("cat")
    private static class Cat extends Mammal {}

    @TypeHierarchy("cardinal")
    private static class Cardinal extends Bird {}

    //Case: Hierarchy does not extend to highest class
    private abstract static class Particle{}

    @TypeHierarchy("atom")
    private abstract static class Atom extends Particle{}

    @TypeHierarchy("calcium")
    private static class Calcium extends Atom {}

    private static class Helium extends Atom {}
}
