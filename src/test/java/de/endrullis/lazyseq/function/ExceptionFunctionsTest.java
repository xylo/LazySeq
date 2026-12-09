package de.endrullis.lazyseq.function;

import org.testng.annotations.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiPredicate;
import java.util.function.Predicate;

import static org.fest.assertions.api.Assertions.assertThat;

/**
 * Tests for the default and static methods of the exception aware functional interfaces.
 */
public class ExceptionFunctionsTest {

	private static final ExceptionPredicate<Integer, IOException> IS_EVEN = i -> i % 2 == 0;
	private static final ExceptionPredicate<Integer, IOException> IS_POSITIVE = i -> i > 0;
	private static final Predicate<Integer> IS_POSITIVE_PLAIN = i -> i > 0;

	private static final ExceptionBiPredicate<Integer, Integer, IOException> SUM_IS_EVEN = (a, b) -> (a + b) % 2 == 0;
	private static final ExceptionBiPredicate<Integer, Integer, IOException> BOTH_POSITIVE = (a, b) -> a > 0 && b > 0;
	private static final BiPredicate<Integer, Integer> BOTH_POSITIVE_PLAIN = (a, b) -> a > 0 && b > 0;

	@Test
	public void testExceptionPredicateComposition() throws Exception {
		assertThat(IS_EVEN.and(IS_POSITIVE_PLAIN).test(2)).isTrue();
		assertThat(IS_EVEN.and(IS_POSITIVE_PLAIN).test(-2)).isFalse();
		assertThat(IS_EVEN.and(IS_POSITIVE).test(2)).isTrue();
		assertThat(IS_EVEN.and(IS_POSITIVE).test(3)).isFalse();
		assertThat(IS_EVEN.or(IS_POSITIVE_PLAIN).test(3)).isTrue();
		assertThat(IS_EVEN.or(IS_POSITIVE_PLAIN).test(-3)).isFalse();
		assertThat(IS_EVEN.or(IS_POSITIVE).test(-2)).isTrue();
		assertThat(IS_EVEN.or(IS_POSITIVE).test(-3)).isFalse();
		assertThat(IS_EVEN.negate().test(3)).isTrue();
		assertThat(IS_EVEN.negate().test(2)).isFalse();
	}

	@Test
	public void testExceptionPredicateShortCircuits() throws Exception {
		final ExceptionPredicate<Integer, IOException> throwing = i -> {
			throw new IOException("must not be evaluated");
		};

		assertThat(IS_EVEN.and(throwing).test(3)).isFalse();
		assertThat(IS_EVEN.or(throwing).test(2)).isTrue();
	}

	@Test
	public void testExceptionPredicateIsEqual() {
		assertThat(ExceptionPredicate.isEqual("a").test("a")).isTrue();
		assertThat(ExceptionPredicate.isEqual("a").test("b")).isFalse();
		assertThat(ExceptionPredicate.isEqual(null).test(null)).isTrue();
		assertThat(ExceptionPredicate.isEqual(null).test("a")).isFalse();
	}

	@Test
	public void testExceptionBiPredicateComposition() throws Exception {
		assertThat(SUM_IS_EVEN.and(BOTH_POSITIVE_PLAIN).test(1, 1)).isTrue();
		assertThat(SUM_IS_EVEN.and(BOTH_POSITIVE_PLAIN).test(-1, 1)).isFalse();
		assertThat(SUM_IS_EVEN.and(BOTH_POSITIVE).test(1, 3)).isTrue();
		assertThat(SUM_IS_EVEN.and(BOTH_POSITIVE).test(1, 2)).isFalse();
		assertThat(SUM_IS_EVEN.or(BOTH_POSITIVE_PLAIN).test(1, 2)).isTrue();
		assertThat(SUM_IS_EVEN.or(BOTH_POSITIVE_PLAIN).test(-1, 2)).isFalse();
		assertThat(SUM_IS_EVEN.or(BOTH_POSITIVE).test(-1, -1)).isTrue();
		assertThat(SUM_IS_EVEN.or(BOTH_POSITIVE).test(-1, 2)).isFalse();
		assertThat(SUM_IS_EVEN.negate().test(1, 2)).isTrue();
		assertThat(SUM_IS_EVEN.negate().test(1, 1)).isFalse();
	}

	@Test
	public void testExceptionBiPredicateIsEqual() {
		assertThat(ExceptionBiPredicate.isEqual(1).test(1)).isTrue();
		assertThat(ExceptionBiPredicate.isEqual(1).test(2)).isFalse();
		assertThat(ExceptionBiPredicate.isEqual(null).test(null)).isTrue();
	}

	@Test
	public void testExceptionConsumerAndThen() throws Exception {
		final List<String> calls = new ArrayList<>();
		final ExceptionConsumer<String, IOException> first = s -> calls.add("first " + s);
		final ExceptionConsumer<String, IOException> second = s -> calls.add("second " + s);

		first.andThen(second).accept("x");

		assertThat(calls).containsExactly("first x", "second x");
	}

	@Test
	public void testExceptionBiConsumerAndThen() throws Exception {
		final List<String> calls = new ArrayList<>();
		final ExceptionBiConsumer<String, Integer, IOException> first = (s, i) -> calls.add("first " + s + i);
		final ExceptionBiConsumer<String, Integer, IOException> second = (s, i) -> calls.add("second " + s + i);

		first.andThen(second).accept("x", 1);

		assertThat(calls).containsExactly("first x1", "second x1");
	}

	@Test
	public void testExceptionBiFunctionAndThen() throws Exception {
		final ExceptionBiFunction<Integer, Integer, Integer, IOException> sum = (a, b) -> a + b;
		final ExceptionFunction<Integer, String, IOException> describe = i -> "sum=" + i;

		assertThat(sum.andThen(describe).apply(1, 2)).isEqualTo("sum=3");
	}

	@Test(expectedExceptions = IOException.class)
	public void testExceptionIsPropagatedThroughComposition() throws Exception {
		final ExceptionConsumer<String, IOException> first = s -> {
			throw new IOException("failed");
		};
		final List<String> calls = new ArrayList<>();
		final ExceptionConsumer<String, IOException> second = calls::add;

		try {
			first.andThen(second).accept("x");
		} finally {
			assertThat(calls).isEmpty();
		}
	}

}
