package de.endrullis.lazyseq;

import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.fest.assertions.api.Assertions.assertThat;
import static org.fest.assertions.api.Assertions.failBecauseExceptionWasNotThrown;

/**
 * Tests for {@link Option}, {@link Some} and {@link None} not covered by the other Option tests.
 */
public class OptionTest extends AbstractBaseTestCase {

	@Test
	public void shouldMapSome() {
		assertThat(Option.of(2).map(x -> x * 10)).isEqualTo(Option.of(20));
	}

	@Test
	public void shouldMapSomeToNoneIfMapperReturnsNull() {
		assertThat(Option.of(2).map(x -> null)).isEqualTo(Option.none());
	}

	@Test
	public void shouldMapNoneToNone() {
		assertThat(Option.<Integer>none().map(x -> x * 10)).isEqualTo(Option.none());
	}

	@Test
	public void shouldFlatMap() {
		assertThat(Option.of(2).flatMap(x -> Option.of(x + 1))).isEqualTo(Option.of(3));
		assertThat(Option.of(2).flatMap(x -> Option.<Integer>none())).isEqualTo(Option.none());
		assertThat(Option.<Integer>none().flatMap(x -> Option.of(x + 1))).isEqualTo(Option.none());
	}

	@Test
	public void shouldCallConsumerOnlyForSome() {
		final List<Integer> visited = new ArrayList<>();

		Option.of(1).forEach(visited::add);
		Option.<Integer>none().forEach(visited::add);

		assertThat(visited).containsExactly(1);
	}

	@Test
	public void shouldConvertToOptional() {
		assertThat(Option.of(1).toOptional()).isEqualTo(Optional.of(1));
		assertThat(Option.none().toOptional()).isEqualTo(Optional.empty());
	}

	@Test
	public void shouldConvertToList() {
		assertThat(Option.of(1).toList()).containsExactly(1);
		assertThat(Option.none().toList()).isEmpty();
	}

	@Test
	public void shouldTellIfPresent() {
		assertThat(Option.of(1).isPresent()).isTrue();
		assertThat(Option.none().isPresent()).isFalse();
		assertThat(Option.of(1).isEmpty()).isFalse();
		assertThat(Option.none().isEmpty()).isTrue();
	}

	@Test(expectedExceptions = NoSuchElementException.class)
	public void shouldThrowWhenGettingValueOfNone() {
		Option.none().get();
	}

	@Test
	public void shouldIterateOverSome() {
		final Iterator<Integer> iterator = Option.of(1).iterator();

		assertThat(iterator.hasNext()).isTrue();
		assertThat(iterator.next()).isEqualTo(1);
		assertThat(iterator.hasNext()).isFalse();
		try {
			iterator.next();
			failBecauseExceptionWasNotThrown(NoSuchElementException.class);
		} catch (NoSuchElementException ignored) {
		}
	}

	@Test(expectedExceptions = NoSuchElementException.class)
	public void shouldNotIterateOverNone() {
		final Iterator<Object> iterator = Option.none().iterator();

		assertThat(iterator.hasNext()).isFalse();
		iterator.next();
	}

	@Test
	public void shouldImplementEqualsAndHashCode() {
		assertThat(Option.of("a")).isEqualTo(Option.of("a"));
		assertThat(Option.of("a")).isNotEqualTo(Option.of("b"));
		assertThat(Option.of("a")).isNotEqualTo(Option.none());
		assertThat(Option.of("a").hashCode()).isEqualTo(Option.of("a").hashCode());
		assertThat(Option.none().hashCode()).isEqualTo(Option.none().hashCode());
		assertThat(new Some<String>(null)).isEqualTo(new Some<String>(null));
		assertThat(new Some<String>(null).hashCode()).isEqualTo(0);
	}

	@Test
	public void shouldImplementToString() {
		assertThat(Option.of("a").toString()).isEqualTo("Some(a)");
		assertThat(Option.none().toString()).isEqualTo("None");
	}

}
