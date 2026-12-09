package de.endrullis.lazyseq;

import org.testng.annotations.Test;

import static de.endrullis.lazyseq.LazySeq.*;
import static de.endrullis.lazyseq.Shortcuts.t;
import static org.fest.assertions.api.Assertions.assertThat;

/**
 * Tests for smaller methods of {@link LazySeq} that have no test class of their own.
 */
public class LazySeqMiscTest extends AbstractBaseTestCase {

	@Test
	public void shouldReturnLastElement() {
		assertThat(of(1, 2, 3).last()).isEqualTo(3);
		assertThat(cons(1, () -> cons(2, LazySeq::empty)).last()).isEqualTo(2);
	}

	@Test(expectedExceptions = IndexOutOfBoundsException.class)
	public void shouldThrowWhenAskingForLastElementOfEmptySeq() {
		empty().last();
	}

	@Test
	public void shouldReturnLastOption() {
		assertThat(of(1, 2, 3).lastOption()).isEqualTo(Option.of(3));
		assertThat(empty().lastOption()).isEqualTo(Option.none());
	}

	@Test
	public void shouldConcatTwoSeqs() {
		assertThat(of(1, 2).concat(of(3, 4))).containsExactly(1, 2, 3, 4);
		assertThat(of(1, 2).concat(LazySeq.<Integer>empty())).containsExactly(1, 2);
	}

	@Test
	public void shouldConcatInfiniteSeqLazily() {
		assertThat(of(1, 2).concat(numbers(3)).take(4)).containsExactly(1, 2, 3, 4);
	}

	@Test
	public void shouldReturnSubList() {
		assertThat(of(1, 2, 3, 4, 5).subList(1, 3)).containsExactly(2, 3);
		assertThat(numbers(0).subList(2, 4)).containsExactly(2, 3);
	}

	@Test
	public void shouldZipWithIndex() {
		assertThat(of("a", "b", "c").zipWithIndex()).containsExactly(t("a", 0), t("b", 1), t("c", 2));
		assertThat(of("a", "b").zipWithIndex(5)).containsExactly(t("a", 5), t("b", 6));
		assertThat(empty().zipWithIndex()).isEmpty();
	}

	@Test
	public void shouldCountMatchingElements() {
		assertThat(of(1, 2, 3, 4).count(i -> i % 2 == 0)).isEqualTo(2);
		assertThat(LazySeq.<Integer>empty().count(i -> true)).isEqualTo(0);
	}

	@Test
	public void shouldCheckExistsAndForall() {
		assertThat(of(1, 2, 3).exists(i -> i == 2)).isTrue();
		assertThat(of(1, 2, 3).exists(i -> i == 5)).isFalse();
		assertThat(of(1, 2, 3).forall(i -> i > 0)).isTrue();
		assertThat(of(1, 2, 3).forall(i -> i > 1)).isFalse();
		assertThat(LazySeq.<Integer>empty().forall(i -> false)).isTrue();
	}

	@Test
	public void shouldTellIfEmpty() {
		assertThat(of(1).isEmpty()).isFalse();
		assertThat(of(1).nonEmpty()).isTrue();
		assertThat(empty().isEmpty()).isTrue();
		assertThat(empty().nonEmpty()).isFalse();
	}

	@Test
	public void shouldCreateDoubleNumbers() {
		assertThat(numbers(1.5).take(3)).containsExactly(1.5, 2.5, 3.5);
		assertThat(numbers(0.0, 0.5).take(3)).containsExactly(0.0, 0.5, 1.0);
	}

	@Test
	public void shouldReduceSingleElementSeqToThatElement() {
		assertThat(of(5).reduce((a, b) -> a * b)).isEqualTo(Option.of(5));
		assertThat(of(5).stream().reduce((a, b) -> a * b).get()).isEqualTo(5);
	}

	@Test
	public void shouldReturnNoneForMinAndMaxOfEmptySeqThatIsNotNil() {
		final LazyTupleSeq<Integer, Integer> emptyTupleSeq = new LazyTupleSeq<>(LazySeq.<Tuple<Integer, Integer>>empty());

		assertThat(emptyTupleSeq.maxBy(t -> t._1)).isEqualTo(Option.none());
		assertThat(emptyTupleSeq.minBy(t -> t._1)).isEqualTo(Option.none());
		assertThat(emptyTupleSeq.max((t1, t2) -> t1._1 - t2._1)).isEqualTo(Option.none());
		assertThat(emptyTupleSeq.min((t1, t2) -> t1._1 - t2._1)).isEqualTo(Option.none());
	}

}
