package com.abdullah.foodrecipeapp.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.abdullah.foodrecipeapp.exception.DuplicateReviewException;
import com.abdullah.foodrecipeapp.repository.RecipeJsonMapper;
import com.abdullah.foodrecipeapp.repository.RecipeRepository;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntConsumer;
import org.junit.Before;
import org.junit.Test;

/** Stress tests: many threads use the same objects at the same moment. */
public class RecipeConcurrencyTest {

    private static final int THREADS = 8;
    private static final int PER_THREAD = 50;

    private Recipe recipe;

    @Before
    public void setUp() {
        recipe = new RecipeBuilder(1, 10).title("Pancakes").servings(2)
                .addIngredient("Flour", 100, "g").addStep("Mix", 0).build();
    }

    /** Runs the task on several threads that all start at the same moment. */
    private List<Throwable> runInParallel(int threads, IntConsumer task)
            throws InterruptedException {
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch startSignal = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threads);
        List<Throwable> errors = new CopyOnWriteArrayList<>();
        for (int t = 0; t < threads; t++) {
            final int threadNo = t;
            pool.execute(() -> {
                try {
                    startSignal.await();
                    task.accept(threadNo);
                } catch (Throwable e) {
                    errors.add(e);
                } finally {
                    done.countDown();
                }
            });
        }
        startSignal.countDown();
        assertTrue("threads did not finish", done.await(20, TimeUnit.SECONDS));
        pool.shutdownNow();
        return errors;
    }

    @Test
    public void addReview_manyThreadsDifferentUsers_keepsEveryReview()
            throws InterruptedException {
        List<Throwable> errors = runInParallel(THREADS, threadNo -> {
            for (int i = 0; i < PER_THREAD; i++) {
                recipe.addReview(new Review(threadNo * 1000 + i + 1, 3, "ok"));
            }
        });
        assertTrue(errors.toString(), errors.isEmpty());
        assertEquals(THREADS * PER_THREAD, recipe.getReviews().size());
    }

    @Test
    public void addReview_manyThreadsSameUser_exactlyOneSucceeds() throws InterruptedException {
        AtomicInteger saved = new AtomicInteger();
        AtomicInteger duplicates = new AtomicInteger();
        List<Throwable> errors = runInParallel(20, threadNo -> {
            try {
                recipe.addReview(new Review(1, 4, "same user"));
                saved.incrementAndGet();
            } catch (DuplicateReviewException e) {
                duplicates.incrementAndGet();
            }
        });
        assertTrue(errors.toString(), errors.isEmpty());
        assertEquals(1, saved.get());
        assertEquals(19, duplicates.get());
        assertEquals(1, recipe.getReviews().size());
    }

    @Test
    public void savingWhileReviewsAreAdded_neverFails() throws InterruptedException {
        AtomicBoolean running = new AtomicBoolean(true);
        List<Throwable> saverErrors = new CopyOnWriteArrayList<>();
        Thread saver = new Thread(() -> {
            while (running.get()) {
                try {
                    RecipeJsonMapper.toJson(Collections.singletonList(recipe));
                } catch (Throwable e) {
                    saverErrors.add(e);
                    return;
                }
            }
        });
        saver.start();

        List<Throwable> errors = runInParallel(THREADS, threadNo -> {
            for (int i = 0; i < PER_THREAD; i++) {
                recipe.addReview(new Review(threadNo * 1000 + i + 1, 3, "ok"));
            }
        });
        running.set(false);
        saver.join(5000);

        assertTrue(errors.toString(), errors.isEmpty());
        assertTrue(saverErrors.toString(), saverErrors.isEmpty());
        assertEquals(THREADS * PER_THREAD, recipe.getReviews().size());
    }

    @Test
    public void nextId_manyThreads_givesOnlyUniqueIds() throws InterruptedException {
        RecipeRepository repo = RecipeRepository.getInstance();
        Set<Integer> ids = ConcurrentHashMap.newKeySet();
        List<Throwable> errors = runInParallel(THREADS, threadNo -> {
            for (int i = 0; i < PER_THREAD; i++) {
                ids.add(repo.nextId());
            }
        });
        assertTrue(errors.toString(), errors.isEmpty());
        assertEquals(THREADS * PER_THREAD, ids.size());
    }
}