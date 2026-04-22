package com.example.board.common.validators;

import org.owasp.html.HtmlPolicyBuilder;
import org.owasp.html.PolicyFactory;
import org.springframework.stereotype.Component;

import java.util.regex.Pattern;
import org.apache.commons.text.StringEscapeUtils;

@Component
public class HtmlCleaner {
    // 1. 허용할 스타일 속성들 (background-image는 빼고, 안전한 놈들만)
    private static final Pattern ALLOWED_STYLES = Pattern.compile(
        "^((color|background-color|font-weight|text-align|font-size|font-family|line-height|text-decoration|margin|padding|width|height|margin-left):\\s*[^;]+;?\\s*)+$",
        Pattern.CASE_INSENSITIVE
    );

    // 2. 유튜브 iframe 주소 패턴
    private static final Pattern YOUTUBE_PATTERN = Pattern.compile(
        "^https://(www\\.youtube\\.com|youtu\\.be)/embed/.*",
        Pattern.CASE_INSENSITIVE
    );

    // 3. 최종 정책 팩토리
    private static final PolicyFactory HTML_POLICY = new HtmlPolicyBuilder()
        .allowCommonInlineFormattingElements() 
        .allowElements("div", "pre", "br", "h1", "h2", "h3", "h4", "h5", "h6", "ul", "ol", "li", "hr", "blockquote")
        .allowUrlProtocols("http", "https")
        
        // 이미지 허용 (src는 http/https/data(base64) 허용)
        .allowElements("img")

        .allowAttributes("src", "alt", "title", "width", "height").onElements("img")
        //.allowProtocols("img", "src", "http", "https", "data")

        .allowElements("p")
        .allowAttributes("align", "style").onElements("p")

        
        .allowElements("a")
        .allowAttributes("href", "target").onElements("a")
        .allowAttributes("rel")
            .matching(false, "noopener", "noreferrer") 
            .onElements("a")
        .allowElements("span")
        .allowAttributes("style").onElements("span")

        .allowElements("font")
        .allowAttributes("color", "face", "size").onElements("font")

        // 테이블
        .allowElements("table", "thead", "tbody", "tfoot", "tr", "th", "td")
        .allowAttributes("class").onElements("table")        
        .allowAttributes("rowspan", "colspan", "width", "height").onElements("td", "th")        
        .allowAttributes("align").onElements("table", "tr", "td", "th")

        .allowElements("iframe")
        .allowAttributes("src").matching(YOUTUBE_PATTERN).onElements("iframe")
        .allowAttributes("width", "height", "frameborder", "allow").onElements("iframe")        
        .allowAttributes("style").matching(ALLOWED_STYLES).globally()
        .allowAttributes("class").globally()
        
    .toFactory();

    public String htmlCleaning(String target) {
        String cleaned = HTML_POLICY.sanitize(target);
        return StringEscapeUtils.unescapeHtml4(cleaned);
    }
}
