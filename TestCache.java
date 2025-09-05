package lrucache;
/**
 * Beefed-up test suite for LRU Cache
 * Prints verbose logs of operations and state, with pass/fail summary.
 */
public class TestCache {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        runTest("putAndGetBasic", TestCache::putAndGetBasic);
        runTest("evictionWhenCapacityExceeded", TestCache::evictionWhenCapacityExceeded);
        runTest("updateExistingKeyDoesNotIncreaseSizeAndMovesToFront", TestCache::updateExistingKeyDoesNotIncreaseSizeAndMovesToFront);
        runTest("capacityOneBehavior", TestCache::capacityOneBehavior);
        runTest("sizeReflectsNumberOfEntries", TestCache::sizeReflectsNumberOfEntries);
        runTest("constructorRejectsNonPositiveCapacity", TestCache::constructorRejectsNonPositiveCapacity);
        runTest("nullKeyOrValueThrows", TestCache::nullKeyOrValueThrows);
        runTest("manyOperationsSequence", TestCache::manyOperationsSequence);
        runTest("stressEvictionPattern", TestCache::stressEvictionPattern);
        runTest("overwriteHeavyAccessPattern", TestCache::overwriteHeavyAccessPattern);

        System.out.println();
        System.out.println("TEST SUMMARY: passed=" + passed + " failed=" + failed);
        if (failed > 0) {
            System.out.println("Some tests failed. Inspect logs above.");
            System.exit(1);
        } else {
            System.out.println("All tests passed. Nice work!");
            System.exit(0);
        }
    }

    private static void runTest(String name, Runnable test) {
        try {
            test.run();
            System.out.println("[PASS] " + name);
            passed++;
        } catch (Throwable t) {
            System.out.println("[FAIL] " + name + " -> " + t.getClass().getSimpleName() + ": " + t.getMessage());
            t.printStackTrace(System.out);
            failed++;
        }
    }

    /* --- assertion helpers --- */

    private static void assertEquals(Object expected, Object actual) {
        if (expected == null) {
            if (actual != null) fail("Expected null but was: " + actual);
            return;
        }
        if (!expected.equals(actual)) {
            fail("Expected: " + expected + " but was: " + actual);
        }
    }

    private static void assertNull(Object obj) {
        if (obj != null) fail("Expected null but was: " + obj);
    }

    private static void assertTrue(boolean cond, String message) {
        if (!cond) fail("Assertion failed: " + message);
    }

    private static void fail(String message) {
        throw new AssertionError(message);
    }

    private static void assertThrows(Class<? extends Throwable> expectedType, Runnable r, String message) {
        try {
            r.run();
            fail("Expected exception " + expectedType.getSimpleName() + " but none was thrown. " + message);
        } catch (Throwable t) {
            if (!expectedType.isInstance(t)) {
                fail("Expected exception " + expectedType.getSimpleName() +
                        " but got " + t.getClass().getSimpleName() + ". " + message);
            }
        }
    }

    /* --- logging helper --- */
    private static <K,V> void logState(LRUCache<K,V> cache, String msg) {
        System.out.println("  [STATE] " + msg + " | size=" + cache.size());
        // dump all keys by trying get (order is internal but we check presence)
        for (int i = 0; i < 10; i++) { // demo range for small int keys
            Object val = cache.get((K)(Object)i); // unchecked cast for demo
            if (val != null) {
                System.out.println("    key=" + i + " -> " + val);
            }
        }
    }

    /* --- test cases --- */

    private static void putAndGetBasic() {
        LRUCache<Integer, String> cache = new LRUCache<>(3);
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");
        logState(cache, "after 3 inserts");

        assertEquals(3, cache.size());
        assertEquals("one", cache.get(1));
        assertEquals("two", cache.get(2));
        assertEquals("three", cache.get(3));
    }

    private static void evictionWhenCapacityExceeded() {
        LRUCache<Integer, String> cache = new LRUCache<>(2);
        cache.put(1, "one");
        cache.put(2, "two");
        assertEquals("one", cache.get(1)); // bump 1 to MRU
        cache.put(3, "three"); // evict 2
        logState(cache, "after evicting key 2");

        assertNull(cache.get(2));
        assertEquals("one", cache.get(1));
        assertEquals("three", cache.get(3));
    }

    private static void updateExistingKeyDoesNotIncreaseSizeAndMovesToFront() {
        LRUCache<Integer, String> cache = new LRUCache<>(2);
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(1, "one-updated");
        logState(cache, "after updating key 1");

        assertEquals(2, cache.size());
        cache.put(3, "three"); // should evict 2
        assertNull(cache.get(2));
        assertEquals("one-updated", cache.get(1));
    }

    private static void capacityOneBehavior() {
        LRUCache<Integer, String> cache = new LRUCache<>(1);
        cache.put(1, "one");
        cache.put(2, "two"); // evicts 1
        logState(cache, "capacity one test");

        assertNull(cache.get(1));
        assertEquals("two", cache.get(2));
    }

    private static void sizeReflectsNumberOfEntries() {
        LRUCache<Integer, String> cache = new LRUCache<>(3);
        assertEquals(0, cache.size());
        cache.put(10, "ten");
        assertEquals(1, cache.size());
        cache.put(11, "eleven");
        assertEquals(2, cache.size());
        cache.put(10, "ten-updated");
        logState(cache, "after overwrite key 10");

        assertEquals(2, cache.size());
    }

    private static void constructorRejectsNonPositiveCapacity() {
        assertThrows(IllegalArgumentException.class, () -> new LRUCache<Integer, String>(0), "capacity 0");
        assertThrows(IllegalArgumentException.class, () -> new LRUCache<Integer, String>(-1), "negative capacity");
    }

    private static void nullKeyOrValueThrows() {
        LRUCache<String, String> cache = new LRUCache<>(2);
        assertThrows(NullPointerException.class, () -> cache.put(null, "v"), "null key");
        assertThrows(NullPointerException.class, () -> cache.put("k", null), "null value");
        assertThrows(NullPointerException.class, () -> cache.get(null), "get null key");
    }

    private static void manyOperationsSequence() {
        LRUCache<Integer, Integer> c = new LRUCache<>(4);
        c.put(1, 1);
        c.put(2, 2);
        c.put(3, 3);
        c.get(1); // bump 1
        c.put(4, 4);
        c.put(5, 5); // evict 2
        logState(c, "after sequence");

        assertNull(c.get(2));
        assertEquals(1, c.get(1));
        assertEquals(3, c.get(3));
        c.put(6, 6); // more evictions
        assertTrue(c.size() <= 4, "capacity exceeded");
    }

    private static void stressEvictionPattern() {
        LRUCache<Integer, Integer> cache = new LRUCache<>(5);
        for (int i = 0; i < 20; i++) {
            cache.put(i, i*i);
        }
        logState(cache, "after 20 inserts in capacity 5");
        // Only last 5 should remain
        for (int i = 0; i < 15; i++) {
            assertNull(cache.get(i));
        }
        for (int i = 15; i < 20; i++) {
            assertEquals(i*i, cache.get(i));
        }
    }

    private static void overwriteHeavyAccessPattern() {
        LRUCache<Integer, String> cache = new LRUCache<>(3);
        cache.put(1, "a");
        cache.put(2, "b");
        cache.put(3, "c");
        cache.get(1);
        cache.get(2);
        cache.put(1, "a-updated");
        cache.put(4, "d"); // evicts 3
        logState(cache, "after heavy overwrite & access");

        assertNull(cache.get(3));
        assertEquals("a-updated", cache.get(1));
        assertEquals("b", cache.get(2));
        assertEquals("d", cache.get(4));
    }
}