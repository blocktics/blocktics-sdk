package io.blocktics.platform.plugin;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SemverRangeTest {

    @Test
    void matchesStandardRangesAndSnapshots() {
        assertThat(SemverRange.matches("1.0.0", ">=1.0.0 <2.0.0")).isTrue();
        assertThat(SemverRange.matches("1.4.2-SNAPSHOT", ">=1.0.0 <2.0.0")).isTrue();
        assertThat(SemverRange.matches("2.0.0", ">=1.0.0 <2.0.0")).isFalse();
        assertThat(SemverRange.matches("0.9.9", ">=1.0.0 <2.0.0")).isFalse();
    }

    @Test
    void matchesCaretAndWildcard() {
        assertThat(SemverRange.matches("1.5.0", "^1.0.0")).isTrue();
        assertThat(SemverRange.matches("2.0.0", "^1.0.0")).isFalse();
        assertThat(SemverRange.matches("1.0.0", "*")).isTrue();
        assertThat(SemverRange.matches("1.0.0", "")).isTrue();
    }
}
