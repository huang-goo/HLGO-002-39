package com.apptasticsoftware.rssreader.filter;

import com.apptasticsoftware.rssreader.Item;
import com.apptasticsoftware.rssreader.internal.ItemImpl;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

class AuthorFilterTest {

    private Item createItem(String author) {
        var item = new ItemImpl();
        item.setAuthor(author);
        return item;
    }

    @Test
    void whitelistExactMatch() {
        var filter = AuthorFilter.builder()
                .mode(AuthorFilter.Mode.WHITELIST)
                .addExactAuthor("Alice")
                .build();

        assertTrue(filter.test(createItem("Alice")));
        assertFalse(filter.test(createItem("Bob")));
        assertFalse(filter.test(createItem("alice")));
    }

    @Test
    void whitelistMultipleExactAuthors() {
        var filter = AuthorFilter.builder()
                .mode(AuthorFilter.Mode.WHITELIST)
                .addExactAuthor("Alice")
                .addExactAuthor("Bob")
                .build();

        assertTrue(filter.test(createItem("Alice")));
        assertTrue(filter.test(createItem("Bob")));
        assertFalse(filter.test(createItem("Charlie")));
    }

    @Test
    void whitelistExactAuthorsList() {
        var filter = AuthorFilter.builder()
                .mode(AuthorFilter.Mode.WHITELIST)
                .addExactAuthors(List.of("Alice", "Bob"))
                .build();

        assertTrue(filter.test(createItem("Alice")));
        assertTrue(filter.test(createItem("Bob")));
        assertFalse(filter.test(createItem("Charlie")));
    }

    @Test
    void blacklistExactMatch() {
        var filter = AuthorFilter.builder()
                .mode(AuthorFilter.Mode.BLACKLIST)
                .addExactAuthor("Alice")
                .build();

        assertFalse(filter.test(createItem("Alice")));
        assertTrue(filter.test(createItem("Bob")));
    }

    @Test
    void blacklistMultipleExactAuthors() {
        var filter = AuthorFilter.builder()
                .mode(AuthorFilter.Mode.BLACKLIST)
                .addExactAuthor("Alice")
                .addExactAuthor("Bob")
                .build();

        assertFalse(filter.test(createItem("Alice")));
        assertFalse(filter.test(createItem("Bob")));
        assertTrue(filter.test(createItem("Charlie")));
    }

    @Test
    void whitelistRegexPattern() {
        var filter = AuthorFilter.builder()
                .mode(AuthorFilter.Mode.WHITELIST)
                .addRegexPattern("Admin.*")
                .build();

        assertTrue(filter.test(createItem("Admin1")));
        assertTrue(filter.test(createItem("Administrator")));
        assertFalse(filter.test(createItem("User1")));
    }

    @Test
    void whitelistCompiledRegexPattern() {
        var filter = AuthorFilter.builder()
                .mode(AuthorFilter.Mode.WHITELIST)
                .addRegexPattern(Pattern.compile("user_\\d+", Pattern.CASE_INSENSITIVE))
                .build();

        assertTrue(filter.test(createItem("user_123")));
        assertTrue(filter.test(createItem("USER_456")));
        assertFalse(filter.test(createItem("admin_1")));
    }

    @Test
    void blacklistRegexPattern() {
        var filter = AuthorFilter.builder()
                .mode(AuthorFilter.Mode.BLACKLIST)
                .addRegexPattern("Spam.*")
                .build();

        assertFalse(filter.test(createItem("SpamBot")));
        assertFalse(filter.test(createItem("Spammer")));
        assertTrue(filter.test(createItem("Alice")));
    }

    @Test
    void whitelistRegexPatternsList() {
        var filter = AuthorFilter.builder()
                .mode(AuthorFilter.Mode.WHITELIST)
                .addRegexPatterns(List.of("Admin.*", "Mod.*"))
                .build();

        assertTrue(filter.test(createItem("Admin1")));
        assertTrue(filter.test(createItem("Mod1")));
        assertFalse(filter.test(createItem("User1")));
    }

    @Test
    void combinedExactAndRegex() {
        var filter = AuthorFilter.builder()
                .mode(AuthorFilter.Mode.WHITELIST)
                .addExactAuthor("Alice")
                .addRegexPattern("Admin.*")
                .build();

        assertTrue(filter.test(createItem("Alice")));
        assertTrue(filter.test(createItem("Admin1")));
        assertFalse(filter.test(createItem("Bob")));
    }

    @Test
    void nullAuthor() {
        var whitelistFilter = AuthorFilter.builder()
                .mode(AuthorFilter.Mode.WHITELIST)
                .addExactAuthor("Alice")
                .build();

        assertFalse(whitelistFilter.test(createItem(null)));

        var blacklistFilter = AuthorFilter.builder()
                .mode(AuthorFilter.Mode.BLACKLIST)
                .addExactAuthor("Alice")
                .build();

        assertTrue(blacklistFilter.test(createItem(null)));
    }

    @Test
    void emptyFilterAllowsNoneInWhitelist() {
        var filter = AuthorFilter.builder()
                .mode(AuthorFilter.Mode.WHITELIST)
                .build();

        assertFalse(filter.test(createItem("Alice")));
        assertFalse(filter.test(createItem("Bob")));
    }

    @Test
    void emptyFilterAllowsAllInBlacklist() {
        var filter = AuthorFilter.builder()
                .mode(AuthorFilter.Mode.BLACKLIST)
                .build();

        assertTrue(filter.test(createItem("Alice")));
        assertTrue(filter.test(createItem("Bob")));
    }

    @Test
    void defaultModeIsWhitelist() {
        var filter = AuthorFilter.builder()
                .addExactAuthor("Alice")
                .build();

        assertTrue(filter.test(createItem("Alice")));
        assertFalse(filter.test(createItem("Bob")));
    }

    @Test
    void nullItemThrowsException() {
        var filter = AuthorFilter.builder().build();
        assertThrows(NullPointerException.class, () -> filter.test(null));
    }

    @Test
    void builderNullChecks() {
        var builder = AuthorFilter.builder();
        assertThrows(NullPointerException.class, () -> builder.mode(null));
        assertThrows(NullPointerException.class, () -> builder.addExactAuthor(null));
        assertThrows(NullPointerException.class, () -> builder.addExactAuthors(null));
        assertThrows(NullPointerException.class, () -> builder.addRegexPattern((String) null));
        assertThrows(NullPointerException.class, () -> builder.addRegexPattern((Pattern) null));
        assertThrows(NullPointerException.class, () -> builder.addRegexPatterns(null));
    }

    @Test
    void builderExactAuthorsListNullElement() {
        var builder = AuthorFilter.builder();
        assertThrows(NullPointerException.class, () -> builder.addExactAuthors(List.of("Alice", null)));
    }

    @Test
    void builderRegexPatternsListNullElement() {
        var builder = AuthorFilter.builder();
        assertThrows(NullPointerException.class, () -> builder.addRegexPatterns(List.of("A.*", null)));
    }

    @Test
    void integrationWithRssReader() {
        var filter = AuthorFilter.builder()
                .mode(AuthorFilter.Mode.WHITELIST)
                .addExactAuthor("alice@example.com")
                .build();

        var inputStream = getClass().getClassLoader().getResourceAsStream("filter/rss-author-filter-test.xml");
        assertNotNull(inputStream, "Test RSS file not found");

        var items = new com.apptasticsoftware.rssreader.RssReader()
                .addItemFilter(filter)
                .read(inputStream)
                .toList();

        assertEquals(2, items.size());
        assertTrue(items.stream().allMatch(i -> i.getAuthor().isPresent()));
        assertTrue(items.stream().allMatch(i -> "alice@example.com".equals(i.getAuthor().get())));
    }
}
