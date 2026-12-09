package de.endrullis.lazyseq;

import de.endrullis.lazyseq.function.ExceptionBiConsumer;
import de.endrullis.lazyseq.function.ExceptionBiFunction;
import de.endrullis.lazyseq.function.ExceptionBiPredicate;
import org.testng.annotations.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;

import static de.endrullis.lazyseq.Shortcuts.*;
import static org.fest.assertions.api.Assertions.assertThat;

/**
 * @author Stefan Endrullis (endrullis@iat.uni-leipzig.de)
 */
public class ShortcutsTest {

	@Test
	public void testJavaMapCreationViaJMap() throws Exception {
		// given
		Map<Integer, String> map1 = jMap(t(1, "a"), t(2, "b"));
		Map<Integer, String> map2 = new HashMap<Integer, String>() {{
			put(1, "a");
			put(2, "b");
		}};

		//then
		assertThat(map1).isEqualTo(map2);
	}

	@Test
	public void testJavaListAndSetCreation() {
		assertThat(jList(1, 2, 2)).containsExactly(1, 2, 2);
		assertThat(jSet(1, 2, 2)).containsOnly(1, 2);
	}

	@Test
	public void testLazySeqCreationViaLs() {
		assertThat(ls("a")).containsExactly("a");
		assertThat(ls("a", "b")).containsExactly("a", "b");
		assertThat(ls(jList("a", "b"))).containsExactly("a", "b");
		assertThat(ls(jList("a", "b").iterator())).containsExactly("a", "b");
	}

	@Test
	public void testLazyTupleSeqCreationViaLts() {
		assertThat(lts(t(1, "a"))).containsExactly(t(1, "a"));
		assertThat(lts(t(1, "a"), t(2, "b"))).containsExactly(t(1, "a"), t(2, "b"));
		assertThat(lts(jList(t(1, "a"), t(2, "b")))).containsExactly(t(1, "a"), t(2, "b"));
		assertThat(lts(jList(t(1, "a"), t(2, "b")).iterator())).containsExactly(t(1, "a"), t(2, "b"));
		assertThat(lts(LazySeq.of(t(1, "a"), t(2, "b")))).containsExactly(t(1, "a"), t(2, "b"));
		assertThat(lts(jMap(t(1, "a"), t(2, "b")))).containsOnly(t(1, "a"), t(2, "b"));
	}

	@Test
	public void testTupledFunctions() throws Exception {
		final BiFunction<Integer, String, String> function = (i, s) -> s + i;
		final BiPredicate<Integer, String> predicate = (i, s) -> i > 1;
		final List<String> consumed = new ArrayList<>();
		final BiConsumer<Integer, String> consumer = (i, s) -> consumed.add(s + i);

		assertThat(tupled(function).apply(t(1, "a"))).isEqualTo("a1");
		assertThat(tupled(predicate).test(t(1, "a"))).isFalse();
		assertThat(tupled(predicate).test(t(2, "a"))).isTrue();
		tupled(consumer).accept(t(3, "c"));
		assertThat(consumed).containsExactly("c3");
	}

	@Test
	public void testTupledExceptionFunctions() throws Exception {
		final ExceptionBiFunction<Integer, String, String, IOException> function = (i, s) -> s + i;
		final ExceptionBiPredicate<Integer, String, IOException> predicate = (i, s) -> i > 1;
		final List<String> consumed = new ArrayList<>();
		final ExceptionBiConsumer<Integer, String, IOException> consumer = (i, s) -> consumed.add(s + i);

		assertThat(tupledEx(function).apply(t(1, "a"))).isEqualTo("a1");
		assertThat(tupledEx(predicate).test(t(2, "a"))).isTrue();
		tupledEx(consumer).accept(t(3, "c"));
		assertThat(consumed).containsExactly("c3");
	}

	@Test(expectedExceptions = IOException.class)
	public void testTupledExceptionFunctionPropagatesException() throws Exception {
		final ExceptionBiFunction<Integer, String, String, IOException> function = (i, s) -> {
			throw new IOException("failed");
		};

		tupledEx(function).apply(t(1, "a"));
	}

}
