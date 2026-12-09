package de.endrullis.lazyseq;

import de.endrullis.lazyseq.function.ExceptionBiConsumer;
import de.endrullis.lazyseq.function.ExceptionBiPredicate;
import org.testng.annotations.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import static de.endrullis.lazyseq.Shortcuts.*;
import static org.fest.assertions.api.Assertions.assertThat;

/**
 * Tests for the tuple specific methods of {@link LazyTupleSeq}.
 */
public class LazyTupleSeqTest extends AbstractBaseTestCase {

	private static final ExceptionBiPredicate<Integer, String, IOException> THROWING_PREDICATE = (k, v) -> {
		throw new IOException("predicate failed for " + k);
	};

	private LazyTupleSeq<Integer, String> abc() {
		return lts(t(1, "a"), t(2, "b"), t(3, "c"));
	}

	private LazyTupleSeq<Integer, String> empty() {
		return lts(LazySeq.<Tuple<Integer, String>>empty());
	}

	@Test
	public void shouldReturnHeadOption() {
		assertThat(abc().headOption()).isEqualTo(Option.of(t(1, "a")));
		assertThat(empty().headOption()).isEqualTo(Option.none());
	}

	@Test
	public void shouldReturnTail() {
		assertThat(abc().tail()).containsExactly(t(2, "b"), t(3, "c"));
	}

	@Test
	public void shouldReturnSizeAndEmptiness() {
		assertThat(abc().size()).isEqualTo(3);
		assertThat(abc().isEmpty()).isFalse();
		assertThat(empty().size()).isEqualTo(0);
		assertThat(empty().isEmpty()).isTrue();
	}

	@Test
	public void shouldMapWithBiFunction() {
		assertThat(abc().map((k, v) -> v + k)).containsExactly("a1", "b2", "c3");
	}

	@Test
	public void shouldFlatMapWithBiFunction() {
		assertThat(abc().flatMap((k, v) -> jList(v, v.toUpperCase()))).containsExactly("a", "A", "b", "B", "c", "C");
	}

	@Test
	public void shouldFlatMapWithFunction() {
		assertThat(abc().flatMap(t -> jList(t._1))).containsExactly(1, 2, 3);
	}

	@Test
	public void shouldFilterWithBiPredicate() {
		final LazyTupleSeq<Integer, String> filtered = abc().filter((k, v) -> k != 2);

		assertThat(filtered).containsExactly(t(1, "a"), t(3, "c"));
		assertThat(filtered.keys()).containsExactly(1, 3);
	}

	@Test
	public void shouldFilterWithPredicate() {
		assertThat(abc().filter(t -> t._2.equals("b"))).containsExactly(t(2, "b"));
	}

	@Test
	public void shouldFindWithBiPredicate() {
		assertThat(abc().find((k, v) -> v.equals("b"))).isEqualTo(Option.of(t(2, "b")));
		assertThat(abc().find((k, v) -> k > 5)).isEqualTo(Option.none());
	}

	@Test
	public void shouldTakeWhile() {
		assertThat(abc().takeWhile((k, v) -> k < 3)).containsExactly(t(1, "a"), t(2, "b"));
		assertThat(abc().takeWhile(t -> t._1 < 2)).containsExactly(t(1, "a"));
	}

	@Test
	public void shouldDropWhile() {
		assertThat(abc().dropWhile((k, v) -> k < 3)).containsExactly(t(3, "c"));
		assertThat(abc().dropWhile(t -> t._1 < 2)).containsExactly(t(2, "b"), t(3, "c"));
	}

	@Test
	public void shouldSortByNaturalOrderOfKeysThenValues() {
		final LazyTupleSeq<Integer, String> unsorted = lts(t(2, "b"), t(1, "z"), t(2, "a"), t(1, "y"));

		assertThat(unsorted.sorted()).containsExactly(t(1, "y"), t(1, "z"), t(2, "a"), t(2, "b"));
	}

	@Test
	public void shouldSortWithComparator() {
		final Comparator<Tuple<Integer, String>> byValueDescending = (t1, t2) -> t2._2.compareTo(t1._2);

		assertThat(abc().sorted(byValueDescending)).containsExactly(t(3, "c"), t(2, "b"), t(1, "a"));
	}

	@Test
	public void shouldSortByAttribute() {
		final LazyTupleSeq<Integer, String> seq = lts(t(1, "c"), t(2, "a"), t(3, "b"));

		assertThat(seq.sortedBy((k, v) -> v)).containsExactly(t(2, "a"), t(3, "b"), t(1, "c"));
		assertThat(seq.sortedBy(t -> -t._1)).containsExactly(t(3, "b"), t(2, "a"), t(1, "c"));
	}

	@Test
	public void shouldTakeElements() {
		assertThat(abc().take(2)).containsExactly(t(1, "a"), t(2, "b"));
	}

	@Test
	public void shouldCallBiConsumerForEachElement() {
		final List<String> visited = new ArrayList<>();

		abc().forEach((k, v) -> visited.add(k + v));

		assertThat(visited).containsExactly("1a", "2b", "3c");
	}

	@Test
	public void shouldCallExceptionBiConsumerForEachElement() throws Exception {
		final List<String> visited = new ArrayList<>();
		final ExceptionBiConsumer<Integer, String, IOException> consumer = (k, v) -> visited.add(k + v);

		abc().forEachEx(consumer);

		assertThat(visited).containsExactly("1a", "2b", "3c");
	}

	@Test(expectedExceptions = IOException.class)
	public void shouldPropagateExceptionOfExceptionBiConsumer() throws Exception {
		final ExceptionBiConsumer<Integer, String, IOException> consumer = (k, v) -> {
			throw new IOException("consumer failed");
		};

		abc().forEachEx(consumer);
	}

	@Test
	public void shouldFindMaxAndMinByBiFunction() {
		final LazyTupleSeq<Integer, String> seq = lts(t(1, "b"), t(2, "c"), t(3, "a"));

		assertThat(seq.maxBy((k, v) -> v)).isEqualTo(Option.of(t(2, "c")));
		assertThat(seq.minBy((k, v) -> v)).isEqualTo(Option.of(t(3, "a")));
		assertThat(empty().maxBy((k, v) -> v)).isEqualTo(Option.none());
	}

	@Test
	public void shouldReturnKeysAndValues() {
		assertThat(abc().keys()).containsExactly(1, 2, 3);
		assertThat(abc().values()).containsExactly("a", "b", "c");
	}

	@Test
	public void shouldSwapKeysAndValues() {
		assertThat(abc().swap()).containsExactly(t("a", 1), t("b", 2), t("c", 3));
	}

	@Test
	public void shouldMapKeysAndValues() {
		assertThat(abc().mapKeys(k -> k * 10)).containsExactly(t(10, "a"), t(20, "b"), t(30, "c"));
		assertThat(abc().mapValues(String::toUpperCase)).containsExactly(t(1, "A"), t(2, "B"), t(3, "C"));
	}

	@Test
	public void shouldConvertToMap() {
		assertThat(abc().toMap()).isEqualTo(jMap(t(1, "a"), t(2, "b"), t(3, "c")));
	}

	@Test
	public void shouldBeCreatedFromMap() {
		final Map<Integer, String> map = jMap(t(1, "a"), t(2, "b"));
		final LazyTupleSeq<Integer, String> seq = lts(map);

		assertThat(seq.size()).isEqualTo(2);
		assertThat(seq).containsOnly(t(1, "a"), t(2, "b"));
		assertThat(seq.toMap()).isEqualTo(map);
		assertThat(lts(jMap()).isEmpty()).isTrue();
	}

	@Test
	public void shouldMatchWithBiPredicates() {
		assertThat(abc().anyMatch((k, v) -> v.equals("c"))).isTrue();
		assertThat(abc().anyMatch((k, v) -> k > 3)).isFalse();
		assertThat(abc().allMatch((k, v) -> k > 0)).isTrue();
		assertThat(abc().allMatch((k, v) -> k > 1)).isFalse();
		assertThat(abc().noneMatch((k, v) -> k > 3)).isTrue();
		assertThat(abc().noneMatch((k, v) -> k > 2)).isFalse();
		assertThat(abc().exists((k, v) -> v.equals("a"))).isTrue();
		assertThat(abc().forall((k, v) -> v.length() == 1)).isTrue();
		assertThat(abc().count((k, v) -> k % 2 == 1)).isEqualTo(2);
	}

	@Test
	public void shouldMatchWithExceptionBiPredicates() throws Exception {
		final ExceptionBiPredicate<Integer, String, IOException> isB = (k, v) -> v.equals("b");
		final ExceptionBiPredicate<Integer, String, IOException> isPositive = (k, v) -> k > 0;

		assertThat(abc().anyMatchEx(isB)).isTrue();
		assertThat(abc().allMatchEx(isB)).isFalse();
		assertThat(abc().allMatchEx(isPositive)).isTrue();
		assertThat(abc().noneMatchEx(isB)).isFalse();
		assertThat(abc().existsEx(isB)).isTrue();
		assertThat(abc().forallEx(isPositive)).isTrue();
	}

	@Test(expectedExceptions = IOException.class)
	public void shouldPropagateExceptionOfAnyMatchEx() throws Exception {
		abc().anyMatchEx(THROWING_PREDICATE);
	}

	@Test(expectedExceptions = IOException.class)
	public void shouldPropagateExceptionOfAllMatchEx() throws Exception {
		abc().allMatchEx(THROWING_PREDICATE);
	}

	@Test(expectedExceptions = IOException.class)
	public void shouldPropagateExceptionOfNoneMatchEx() throws Exception {
		abc().noneMatchEx(THROWING_PREDICATE);
	}

	@Test(expectedExceptions = IOException.class)
	public void shouldPropagateExceptionOfExistsEx() throws Exception {
		abc().existsEx(THROWING_PREDICATE);
	}

	@Test(expectedExceptions = IOException.class)
	public void shouldPropagateExceptionOfForallEx() throws Exception {
		abc().forallEx(THROWING_PREDICATE);
	}

	@Test
	public void shouldNotEvaluateExceptionPredicatesOnEmptySeq() throws Exception {
		assertThat(empty().anyMatchEx(THROWING_PREDICATE)).isFalse();
		assertThat(empty().allMatchEx(THROWING_PREDICATE)).isTrue();
	}

}
