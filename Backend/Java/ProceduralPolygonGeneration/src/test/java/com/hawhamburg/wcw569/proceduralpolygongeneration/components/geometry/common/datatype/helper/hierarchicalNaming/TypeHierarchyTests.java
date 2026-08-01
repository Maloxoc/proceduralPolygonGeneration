package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.helper.hierarchicalNaming;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class TypeHierarchyTests {
    @Test
    public void testTypeHierarchy() {
        assertEquals("dog", TypePath.of(Dog.class, true).toString());
        assertEquals("living.animal.bird.cardinal", TypePath.of(Cardinal.class, false).toString());
        assertThrows(IllegalArgumentException.class, () -> TypePath.of(Cat.class, false));
    }

    @TypeHierarchy("living")
    private abstract static class Living{}

    @TypeHierarchy("animal")
    private abstract static class Animal extends Living {}

    private abstract static class Mammal extends Animal {}

    @TypeHierarchy("bird")
    private abstract static class Bird extends Animal {}

    @TypeHierarchy("dog")
    private static class Dog extends Mammal {}

    @TypeHierarchy("cat")
    private static class Cat extends Mammal {}

    @TypeHierarchy("cardinal")
    private static class Cardinal extends Bird {}
}
