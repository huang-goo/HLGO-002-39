package com.apptasticsoftware.rssreader.filter;

import com.apptasticsoftware.rssreader.Item;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

public final class AuthorFilter implements ItemFilter {

    public enum Mode {
        WHITELIST,
        BLACKLIST
    }

    private final Mode mode;
    private final List<String> exactAuthors;
    private final List<Pattern> regexPatterns;

    private AuthorFilter(Builder builder) {
        this.mode = builder.mode;
        this.exactAuthors = List.copyOf(builder.exactAuthors);
        this.regexPatterns = List.copyOf(builder.regexPatterns);
    }

    @Override
    public boolean test(Item item) {
        Objects.requireNonNull(item, "Item must not be null");
        String author = item.getAuthor().orElse(null);
        boolean matches = matches(author);
        return mode == Mode.WHITELIST ? matches : !matches;
    }

    private boolean matches(String author) {
        if (author == null) {
            return false;
        }
        for (String exact : exactAuthors) {
            if (author.equals(exact)) {
                return true;
            }
        }
        for (Pattern pattern : regexPatterns) {
            if (pattern.matcher(author).matches()) {
                return true;
            }
        }
        return false;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private Mode mode = Mode.WHITELIST;
        private final List<String> exactAuthors = new ArrayList<>();
        private final List<Pattern> regexPatterns = new ArrayList<>();

        private Builder() {
        }

        public Builder mode(Mode mode) {
            this.mode = Objects.requireNonNull(mode, "Mode must not be null");
            return this;
        }

        public Builder addExactAuthor(String author) {
            Objects.requireNonNull(author, "Author must not be null");
            this.exactAuthors.add(author);
            return this;
        }

        public Builder addExactAuthors(List<String> authors) {
            Objects.requireNonNull(authors, "Authors list must not be null");
            authors.forEach(a -> Objects.requireNonNull(a, "Author must not be null"));
            this.exactAuthors.addAll(authors);
            return this;
        }

        public Builder addRegexPattern(String regex) {
            Objects.requireNonNull(regex, "Regex pattern must not be null");
            this.regexPatterns.add(Pattern.compile(regex));
            return this;
        }

        public Builder addRegexPattern(Pattern pattern) {
            Objects.requireNonNull(pattern, "Pattern must not be null");
            this.regexPatterns.add(pattern);
            return this;
        }

        public Builder addRegexPatterns(List<String> regexPatterns) {
            Objects.requireNonNull(regexPatterns, "Regex patterns list must not be null");
            regexPatterns.forEach(r -> Objects.requireNonNull(r, "Regex pattern must not be null"));
            this.regexPatterns.addAll(regexPatterns.stream().map(Pattern::compile).toList());
            return this;
        }

        public AuthorFilter build() {
            return new AuthorFilter(this);
        }
    }
}
