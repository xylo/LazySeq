package de.endrullis.lazyseq;

import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static de.endrullis.lazyseq.LazySeq.numbers;
import static java.util.Arrays.asList;
import static java.util.stream.Collectors.toList;
import static org.fest.assertions.api.Assertions.assertThat;

/**
 * @author Tomasz Nurkiewicz
 * @since 5/12/13, 2:13 PM
 */
public class LazySeqStreamTest extends AbstractBaseTestCase {

	@Test
	public void shouldInvokeMultipleOperationsOnLazySeqAndProduceLazySeq() throws Exception {
		//given
		final LazySeq<Integer> oneToTwenty = numbers(1).take(20);

		//when
		final LazySeq<Integer> collected = stackedStream(oneToTwenty).collect(LazySeq.toLazySeq());

		//then
		assertThat(collected).isEqualTo(LazySeq.of(5, 6, 7, 8, 9, 10, 11, 12, 13, 14));
	}

	@Test
	public void shouldInvokeMultipleOperationsOnLazySeq() throws Exception {
		//given
		final LazySeq<Integer> oneToTwenty = numbers(1).take(20);

		//when
		final List<Integer> collected = stackedStream(oneToTwenty).collect(toList());

		//then
		assertThat(collected).isEqualTo(asList(5, 6, 7, 8, 9, 10, 11, 12, 13, 14));
	}

	@Test
	public void shouldInvokeMultipleOperationsAndUseCustomCollector() throws Exception {
		//given
		final LazySeq<Integer> oneToTwenty = numbers(1).take(20);
		final Stream<Integer> integerStream = stackedStream(oneToTwenty);

		//when
		final List<String> collected = integerStream.collect(
				() -> new ArrayList<String>(),
				(list, item) -> list.add(Integer.toString(item)),
				List::addAll
		);

		//then
		assertThat(collected).isEqualTo(asList("5", "6", "7", "8", "9", "10", "11", "12", "13", "14"));
	}

	@Test
	public void shouldInvokeTerminalOperations() throws Exception {
		//given
		final LazySeq<Integer> oneToTwenty = numbers(1).take(20);

		//when
		final Optional<Integer> min = stackedStream(oneToTwenty).min((a, b) -> a - b);

		//then
		assertThat(min).isEqualTo(Optional.of(5));
	}

	@Test
	public void shouldSupportFurtherTerminalOperations() throws Exception {
		//given
		final LazySeq<Integer> oneToFive = numbers(1).take(5);

		//then
		assertThat(oneToFive.stream().reduce(0, Integer::sum)).isEqualTo(15);
		assertThat(oneToFive.stream().reduce(Integer::sum)).isEqualTo(Optional.of(15));
		assertThat(oneToFive.stream().reduce(0, (acc, i) -> acc + i, Integer::sum)).isEqualTo(15);
		assertThat(oneToFive.stream().max((a, b) -> a - b)).isEqualTo(Optional.of(5));
		assertThat(oneToFive.stream().count()).isEqualTo(5L);
		assertThat(oneToFive.stream().anyMatch(i -> i == 3)).isTrue();
		assertThat(oneToFive.stream().allMatch(i -> i > 0)).isTrue();
		assertThat(oneToFive.stream().noneMatch(i -> i > 5)).isTrue();
		assertThat(oneToFive.stream().findFirst()).isEqualTo(Optional.of(1));
		assertThat(oneToFive.stream().findAny()).isEqualTo(Optional.of(1));
		assertThat(LazySeq.<Integer>empty().stream().findFirst()).isEqualTo(Optional.empty());
		assertThat(oneToFive.stream().toArray()).isEqualTo(new Object[]{1, 2, 3, 4, 5});
		assertThat(oneToFive.stream().toArray(Integer[]::new)).isEqualTo(new Integer[]{1, 2, 3, 4, 5});
	}

	@Test
	public void shouldPeekAndIterate() throws Exception {
		//given
		final List<Integer> peeked = new ArrayList<>();
		final List<Integer> iterated = new ArrayList<>();

		//when
		numbers(1).take(3).stream().peek(peeked::add).iterator().forEachRemaining(iterated::add);
		numbers(1).take(3).stream().sorted((a, b) -> b - a).forEachOrdered(iterated::add);

		//then
		assertThat(peeked).containsExactly(1, 2, 3);
		assertThat(iterated).containsExactly(1, 2, 3, 3, 2, 1);
	}

	@Test
	public void shouldRunCloseHandlers() throws Exception {
		//given
		final List<String> closed = new ArrayList<>();
		final Stream<Integer> stream = numbers(1).take(3).stream().onClose(() -> closed.add("closed"));

		//when
		stream.close();

		//then
		assertThat(closed).containsExactly("closed");
		assertThat(stream.isParallel()).isFalse();
		assertThat(stream.parallel().isParallel()).isFalse();
	}

	private Stream<Integer> stackedStream(LazySeq<Integer> stream) {
		return stream.stream().
				map(n -> n + 1).
				flatMap(n -> asList(0, n - 1).stream()).
				filter(n -> n != 0).
				skip(4).
				limit(10).
				sorted().
				distinct();
	}

}
