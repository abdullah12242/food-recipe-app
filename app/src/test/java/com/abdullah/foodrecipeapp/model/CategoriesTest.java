package com.abdullah.foodrecipeapp.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.util.HashSet;
import java.util.Set;
import org.junit.Test;

public class CategoriesTest {

    @Test
    public void all_returnsSixCategories() {
        assertEquals(6, Categories.all().size());
    }

    @Test
    public void all_hasUniqueIds() {
        Set<Integer> ids = new HashSet<>();
        for (Category category : Categories.all()) {
            ids.add(category.getCategoryId());
        }
        assertEquals(6, ids.size());
    }

    @Test
    public void all_listCannotBeModified() {
        assertThrows(UnsupportedOperationException.class,
                () -> Categories.all().add(new Category(9, "Extra")));
    }

    @Test
    public void nameOf_knownId_returnsName() {
        assertEquals("Dinner", Categories.nameOf(3));
    }

    @Test
    public void nameOf_zero_returnsUncategorized() {
        assertEquals("Uncategorized", Categories.nameOf(Categories.NONE));
    }

    @Test
    public void nameOf_unknownId_returnsUncategorized() {
        assertEquals("Uncategorized", Categories.nameOf(99));
    }

    @Test
    public void exists_listedIds_returnsTrue() {
        assertTrue(Categories.exists(1));
        assertTrue(Categories.exists(6));
    }

    @Test
    public void exists_zeroUnknownOrNegative_returnsFalse() {
        assertFalse(Categories.exists(0));
        assertFalse(Categories.exists(7));
        assertFalse(Categories.exists(-1));
    }
}