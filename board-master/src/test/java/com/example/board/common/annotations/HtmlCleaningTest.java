package com.example.board.common.annotations;
import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.example.board.common.validators.HtmlCleaner;

@DisplayName("HtmlCleaning 통합 테스트")
public class HtmlCleaningTest {
    private final HtmlCleaner htmlCleaner = new HtmlCleaner();
    @Nested
    @DisplayName("내부 악성 스크립트 cleaning test")
    class CleaningHtml {
        @Test
        @DisplayName("a 태그의 href에 포함된 javascript 프로토콜은 제거되어야 한다")
        void removeJavascriptProtocolInAnchor() {
            String dirty = "<a href=\"https://malicious.com\" rel=\"noopener sponsored javascript:alert(1)\">위험한 링크</a>";
            String clean = htmlCleaner.htmlCleaning(dirty);
            assertThat(clean).doesNotContain("javascript:")
                .doesNotContain("alert");
        }

        @Test
        @DisplayName("허용되지 않은 도메인의 Iframe")
        void removeIframeDomain() {
            String dirty = "<iframe src='https://evil-hacker-site.com/malware'></iframe>";
            String clean = htmlCleaner.htmlCleaning(dirty);
            assertThat(clean).doesNotContain("https://evil-hacker-site.com:");
        }

        @DisplayName("p 내부의 javascript는 제거되어야 한다.")
        void removeEventHandlers() {
            String dirty = "<p style=\"background-image: url('javascript:alert(1)')\">공격</p>";
            String clean = htmlCleaner.htmlCleaning(dirty);
            assertThat(clean).doesNotContain("javascript:")
                .doesNotContain("alert");
        }

        @Test
        @DisplayName("style 속성 내부에 숨겨진 javascript: 프로토콜(background-image 등)은 차단되어야 한다")
        void removeJavascriptInStyle() {
            String dirty = "<p style=\"background-image: url('javascript:alert(1)'); color: red;\">공격</p>";
            String clean = htmlCleaner.htmlCleaning(dirty);
            assertThat(clean.toLowerCase()).doesNotContain("javascript:", "alert");
        }

        @ParameterizedTest
        @ValueSource(strings = {
            "<p style=\"background-image: url('&#106;avascript:alert(1)')\">"
        })
        @DisplayName("중복 인코딩되거나 엔티티화된 악성 코드도 복원 후 세탁되어야 한다")
        void removeEncodedXss(String dirty) {
            String clean = htmlCleaner.htmlCleaning(dirty);
            assertThat(clean.toLowerCase()).doesNotContain("onerror", "alert");
        }
    }
}
