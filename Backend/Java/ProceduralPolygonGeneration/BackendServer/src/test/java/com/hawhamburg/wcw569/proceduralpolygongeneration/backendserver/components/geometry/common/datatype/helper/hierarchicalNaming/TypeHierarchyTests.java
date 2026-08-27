package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.helper.hierarchicalNaming;

import org.junit.jupiter.api.Test;

import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

public class TypeHierarchyTests {
    @Test
    void strictHierarchySucceeds() {
        assertEquals(
                "living.animal.bird.cardinal",
                TypePath.of(Cardinal.class).toString()
        );
    }

    @Test
    void interruptedHierarchyCanBeIgnored() {
        assertEquals(
                "dog",
                TypePath.of(Dog.class, true).toString());

        assertEquals(
                "cat",
                TypePath.of(Cat.class, true).toString());
    }

    @Test
    void interruptedHierarchyThrowsWhenStrict() {
        assertThrows(
                IllegalArgumentException.class,
                () -> TypePath.of(Dog.class));

        assertThrows(
                IllegalArgumentException.class,
                () -> TypePath.of(Cat.class));
    }

    @Test
    void firstClassMustBeAnnotated() {
        assertThrows(
                IllegalArgumentException.class,
                () -> TypePath.of(TypeHierarchyTests.class));

        assertThrows(
                IllegalArgumentException.class,
                () -> TypePath.of(String.class));
    }

    @Test
    void interruptedAndStrictCachesAreIndependent() {
        TypePath strict = TypePath.of(Cardinal.class);

        TypePath lenient = TypePath.of(Cardinal.class, true);

        assertNotSame(strict, lenient);
        assertEquals(strict, lenient);
    }

    @Test
    void cacheReturnsSameInstance() {
        TypePath first = TypePath.of(Calcium.class);

        for (int i = 0; i < 100; i++) {
            assertSame(first, TypePath.of(Calcium.class));
        }

        assertEquals("atom.calcium", TypePath.of(Calcium.class, true).toString());
    }

    @Test
    void testEquals() {
        TypePath first = TypePath.of(Calcium.class, true);
        TypePath second = TypePath.of(Calcium.class, false);

        assertEquals(first, second);
    }

    @Test
    void testNotEquals() {
        TypePath first = TypePath.of(Calcium.class, true);
        TypePath second = TypePath.of(Atom.class, false);
        assertNotEquals(first, second);
    }

    @Test
    void parentChainIsCorrectStrict() {
        parentChainIsCorrect(false);
    }

    private static void parentChainIsCorrect(boolean strict) {
        TypePath path = TypePath.of(Cardinal.class, strict);

        assertEquals("cardinal", path.getName());

        path = path.getParent();
        assertEquals("bird", path.getName());
        assertSame(path, TypePath.of(Bird.class, strict));

        path = path.getParent();
        assertSame(path, TypePath.of(Animal.class, strict));
        assertEquals("animal", path.getName());

        path = path.getParent();
        assertSame(path, TypePath.of(Living.class, strict));
        assertEquals("living", path.getName());

        assertNull(path.getParent());
    }

    @Test
    void parentChainIsCorrectLenient() {
        parentChainIsCorrect(true);
    }

    @Test
    void parallelExecutionNotCreatingMultipleInstances(){
        int amount = 100;

        TypePath[] paths = IntStream.range(0, amount)
                .parallel()
                .mapToObj(i -> TypePath.of(Cardinal.class))
                .toArray(TypePath[]::new);

        for (int i = 1; i < amount; i++) {
            assertSame(paths[0], paths[i]);
        }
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
}
