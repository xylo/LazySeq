package de.endrullis.lazyseq;

import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static de.endrullis.lazyseq.Shortcuts.t;
import static org.fest.assertions.api.Assertions.assertThat;

/**
 * Tests for {@link TupleOption}.
 */
public class TupleOptionTest extends AbstractBaseTestCase {

	private TupleOption<Integer, String> some() {
		return Option.of(1).zip(Option.of("a"));
	}

	private TupleOption<Integer, String> none() {
		return Option.<Integer>none().zip(Option.of("a"));
	}

	@Test
	public void shouldReturnValueOrAlternative() {
		assertThat(some().get()).isEqualTo(t(1, "a"));
		assertThat(some().getOrElse(t(2, "b"))).isEqualTo(t(1, "a"));
		assertThat(none().getOrElse(t(2, "b"))).isEqualTo(t(2, "b"));
		assertThat(some().getOrElse(() -> t(2, "b"))).isEqualTo(t(1, "a"));
		assertThat(none().getOrElse(() -> t(2, "b"))).isEqualTo(t(2, "b"));
		assertThat(some().getOrNull()).isEqualTo(t(1, "a"));
		assertThat(none().getOrNull()).isNull();
	}

	@Test
	public void shouldReturnTupleOptionOrAlternative() {
		final TupleOption<Integer, String> keptValue = some().orElse(t(2, "b"));
		final TupleOption<Integer, String> alternativeValue = none().orElse(t(2, "b"));
		final TupleOption<Integer, String> alternativeFromSupplier = none().orElse(() -> t(2, "b"));

		assertThat(keptValue.get()).isEqualTo(t(1, "a"));
		assertThat(alternativeValue.get()).isEqualTo(t(2, "b"));
		assertThat(alternativeFromSupplier.get()).isEqualTo(t(2, "b"));
		assertThat(some().orElse(() -> t(2, "b")).get()).isEqualTo(t(1, "a"));
	}

	@Test
	public void shouldMapWithFunctionAndBiFunction() {
		assertThat(some().map(t -> t._2 + t._1)).isEqualTo(Option.of("a1"));
		assertThat(some().map((k, v) -> v + k)).isEqualTo(Option.of("a1"));
		assertThat(none().map((k, v) -> v + k)).isEqualTo(Option.none());
	}

	@Test
	public void shouldFlatMapWithFunctionAndBiFunction() {
		assertThat(some().flatMap(t -> Option.of(t._1 + 1))).isEqualTo(Option.of(2));
		assertThat(some().flatMap((k, v) -> Option.of(k + 1))).isEqualTo(Option.of(2));
		assertThat(some().flatMap((k, v) -> Option.<Integer>none())).isEqualTo(Option.none());
		assertThat(none().flatMap((k, v) -> Option.of(k + 1))).isEqualTo(Option.none());
	}

	@Test
	public void shouldFilterWithPredicateAndBiPredicate() {
		assertThat(some().filter(t -> t._1 == 1).isDefined()).isTrue();
		assertThat(some().filter(t -> t._1 == 2).isDefined()).isFalse();
		assertThat(some().filter((k, v) -> v.equals("a")).get()).isEqualTo(t(1, "a"));
		assertThat(some().filter((k, v) -> v.equals("b")).isDefined()).isFalse();
		assertThat(none().filter((k, v) -> true).isDefined()).isFalse();
	}

	@Test
	public void shouldCallConsumerOnlyIfDefined() {
		final List<Tuple<Integer, String>> visited = new ArrayList<>();

		some().forEach(visited::add);
		none().forEach(visited::add);

		assertThat(visited).containsExactly(t(1, "a"));
	}

	@Test
	public void shouldConvertToOptional() {
		assertThat(some().toOptional()).isEqualTo(Optional.of(t(1, "a")));
		assertThat(none().toOptional()).isEqualTo(Optional.empty());
	}

	@Test
	public void shouldConvertToLazyTupleSeq() {
		assertThat(some().tupleSeqIterator()).containsExactly(t(1, "a"));
		assertThat(some().tupleSeqIterator().keys()).containsExactly(1);
		assertThat(none().tupleSeqIterator()).isEmpty();
	}

}
