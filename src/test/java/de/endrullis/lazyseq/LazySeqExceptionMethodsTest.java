package de.endrullis.lazyseq;

import de.endrullis.lazyseq.function.ExceptionConsumer;
import de.endrullis.lazyseq.function.ExceptionFunction;
import de.endrullis.lazyseq.function.ExceptionPredicate;
import org.testng.annotations.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static de.endrullis.lazyseq.LazySeq.of;
import static de.endrullis.lazyseq.Shortcuts.jList;
import static org.fest.assertions.api.Assertions.assertThat;
import static org.fest.assertions.api.Assertions.failBecauseExceptionWasNotThrown;

/**
 * Tests for the methods of {@link LazySeq} that accept functions throwing checked exceptions.
 */
public class LazySeqExceptionMethodsTest extends AbstractBaseTestCase {

	private static final ExceptionPredicate<Integer, IOException> THROWING_PREDICATE = i -> {
		throw new IOException("predicate failed for " + i);
	};

	private static final ExceptionPredicate<Integer, IOException> IS_EVEN = i -> i % 2 == 0;
	private static final ExceptionPredicate<Integer, IOException> IS_POSITIVE = i -> i > 0;

	@Test
	public void shouldMapWithExceptionFunction() {
		final ExceptionFunction<String, Integer, IOException> parse = Integer::parseInt;

		assertThat(of("1", "2", "3").mapEx(parse)).containsExactly(1, 2, 3);
	}

	@Test
	public void shouldWrapCheckedExceptionOfMapEx() {
		final ExceptionFunction<Integer, Integer, IOException> failing = i -> {
			throw new IOException("failed");
		};

		try {
			of(1, 2).mapEx(failing).force();
			failBecauseExceptionWasNotThrown(RuntimeException.class);
		} catch (RuntimeException e) {
			assertThat(e.getCause()).isInstanceOf(IOException.class);
		}
	}

	@Test
	public void shouldFlatMapWithExceptionFunction() {
		final ExceptionFunction<Integer, List<Integer>, IOException> duplicate = i -> jList(i, i);

		assertThat(of(1, 2).flatMapEx(duplicate)).containsExactly(1, 1, 2, 2);
	}

	@Test
	public void shouldWrapCheckedExceptionOfFlatMapEx() {
		final ExceptionFunction<Integer, List<Integer>, IOException> failing = i -> {
			throw new IOException("failed");
		};

		try {
			of(1, 2).flatMapEx(failing).force();
			failBecauseExceptionWasNotThrown(RuntimeException.class);
		} catch (RuntimeException e) {
			assertThat(e.getCause()).isInstanceOf(IOException.class);
		}
	}

	@Test
	public void shouldCallExceptionConsumerForEachElement() throws Exception {
		final List<Integer> visited = new ArrayList<>();
		final ExceptionConsumer<Integer, IOException> consumer = visited::add;

		of(1, 2, 3).forEachEx(consumer);
		LazySeq.<Integer>empty().forEachEx(consumer);

		assertThat(visited).containsExactly(1, 2, 3);
	}

	@Test(expectedExceptions = IOException.class)
	public void shouldPropagateExceptionOfForEachEx() throws Exception {
		final ExceptionConsumer<Integer, IOException> consumer = i -> {
			throw new IOException("failed");
		};

		of(1, 2, 3).forEachEx(consumer);
	}

	@Test
	public void shouldMatchWithExceptionPredicates() throws Exception {
		assertThat(of(1, 2, 3).anyMatchEx(IS_EVEN)).isTrue();
		assertThat(of(1, 3).anyMatchEx(IS_EVEN)).isFalse();
		assertThat(of(1, 2, 3).allMatchEx(IS_POSITIVE)).isTrue();
		assertThat(of(1, 2, 3).allMatchEx(IS_EVEN)).isFalse();
		assertThat(of(1, 3).noneMatchEx(IS_EVEN)).isTrue();
		assertThat(of(1, 2).noneMatchEx(IS_EVEN)).isFalse();
		assertThat(of(1, 2).existsEx(IS_EVEN)).isTrue();
		assertThat(of(1, 2).forallEx(IS_EVEN)).isFalse();
	}

	@Test
	public void shouldNotEvaluateExceptionPredicatesOnEmptySeq() throws Exception {
		assertThat(LazySeq.<Integer>empty().anyMatchEx(THROWING_PREDICATE)).isFalse();
		assertThat(LazySeq.<Integer>empty().allMatchEx(THROWING_PREDICATE)).isTrue();
	}

	@Test
	public void shouldStopEvaluatingAfterFirstMatch() throws Exception {
		final ExceptionPredicate<Integer, IOException> failsAfterOne = i -> {
			if (i > 1) throw new IOException("evaluated too far");
			return true;
		};

		assertThat(of(1, 2, 3).anyMatchEx(failsAfterOne)).isTrue();
	}

	@Test(expectedExceptions = IOException.class)
	public void shouldPropagateExceptionOfAnyMatchEx() throws Exception {
		of(1, 2).anyMatchEx(THROWING_PREDICATE);
	}

	@Test(expectedExceptions = IOException.class)
	public void shouldPropagateExceptionOfAllMatchEx() throws Exception {
		of(1, 2).allMatchEx(THROWING_PREDICATE);
	}

	@Test(expectedExceptions = IOException.class)
	public void shouldPropagateExceptionOfNoneMatchEx() throws Exception {
		of(1, 2).noneMatchEx(THROWING_PREDICATE);
	}

	@Test(expectedExceptions = IOException.class)
	public void shouldPropagateExceptionOfExistsEx() throws Exception {
		of(1, 2).existsEx(THROWING_PREDICATE);
	}

	@Test(expectedExceptions = IOException.class)
	public void shouldPropagateExceptionOfForallEx() throws Exception {
		of(1, 2).forallEx(THROWING_PREDICATE);
	}

}
