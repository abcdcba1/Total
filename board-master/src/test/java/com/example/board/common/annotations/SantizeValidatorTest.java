package com.example.board.common.annotations;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.*;
import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("SantizeValidator 통합 테스트")
class SantizeValidatorTest {

    private static Validator validator;

    @BeforeAll
    static void init() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    @Nested
    @DisplayName("STRICT 모드 테스트")
    class StrictMode {
        
        static class StrictDto {
            @Santize(mode = Santize.Mode.STRICT)
            String content;
            StrictDto(String content) { this.content = content; }
        }

        static class StrictandMaxLengthDto {
            @Santize(mode = Santize.Mode.STRICT, maxLength = 20)
            String content;
            StrictandMaxLengthDto(String content) { this.content = content; }
        }

        @Test
        @DisplayName("일반 텍스트는 허용하지만 어떤 태그든 들어오면 차단한다")
        void blockAnyTag() {
            assertThat(validator.validate(new StrictDto("Pure Text"))).isEmpty();
            assertThat(validator.validate(new StrictDto("<b>Bold</b>"))).isNotEmpty();
            assertThat(validator.validate(new StrictDto("<p>Paragraph</p>"))).isNotEmpty();
        }
        @Test
        @DisplayName("중첩 최대")
        void nesting() {
            String manyNest = "<div>".repeat(50000) + "공격 페이로드 숨기기: %253Cscript%253Ealert(1)%253C/script%253E" + "</div>".repeat(50000);
            assertThat(validator.validate(new StrictDto(manyNest))).isNotEmpty();
        }
        @Test
        @DisplayName("반복 최대")
        void rep() {
            String manyRepScript = "<div></div>".repeat(50000);
            assertThat(validator.validate(new StrictDto(manyRepScript))).isNotEmpty();
            String manyRep = "notscript".repeat(50000);
            assertThat(validator.validate(new StrictDto(manyRep))).isEmpty();
        }
        @Test
        @DisplayName("길이가 너무 길면 차단한다.")
        void tooLong() {
            assertThat(validator.validate(new StrictandMaxLengthDto("a".repeat(20)))).isEmpty();
            assertThat(validator.validate(new StrictandMaxLengthDto("a".repeat(21)))).isNotEmpty();
        }
    }

    @Nested
    @DisplayName("SummerNote (HTML) 모드 테스트")
    class SummerNoteMode {

        static class SummerNoteDTO {
            @Santize(mode = Santize.Mode.HTML)
            String content;
            SummerNoteDTO(String content) { this.content = content; }
        }

        @Test
        @DisplayName("HTML 모드: Summernote 기본 기능 테스트")
        void htmlModeSuccessTest() {
            // 1. 일반적인 에디터 스타일
            String safeHtml = "<p style='color: red; text-align: center;'>안녕하세요</p>";
            assertThat(validator.validate(new SummerNoteDTO(safeHtml))).isEmpty();

            // 2. 유튜브 iframe
            String youtubeHtml = "<iframe src='https://www.youtube.com/embed/dQw4w9WgXcQ' width='560' height='315' allow='fullscreen'></iframe>";
            assertThat(validator.validate(new SummerNoteDTO(youtubeHtml))).isEmpty();

            // 3. 복합 구조
            String complexHtml = "<h3>제목</h3><p>내용 중 <b>굵게</b> 표시</p><img src='http://localhost:8080/media-local/img.jpg'>";
            assertThat(validator.validate(new SummerNoteDTO(complexHtml))).isEmpty();
        }

        @Test
        @DisplayName("HTML 모드: Escape 문자 있을 때 통과 여부 확인")
        void htmlModeEscapeSuccessTest(){
            String escapeHtml = "\"<h1 class=\"\">hi <span style=\"background-color: rgb(255, 156, 0);\"><font color=\"#00ff00\"><b>&lt;&lt;&gt;</b></font></span><b>\"\"\"''나는</b> \u00A0&#160;&quot;&quot;모양이</h1>\"";
            assertThat(validator.validate(new SummerNoteDTO(escapeHtml))).isEmpty();

            String fakeScriptHtml = "<p>&lt;script&gt;alert(\"속았지?\")&lt;/script&gt;</p>";
            assertThat(validator.validate(new SummerNoteDTO(fakeScriptHtml))).isEmpty();
        }

        @Test
        @DisplayName("HTML 모드: Summernote 모든 기능 통과 여부 확인")
        void summerNoteFullTest() {
            // 1. image, video 제외 모든 태그
            String complexHtml = "<h3 class=\"\"><u><span style=\"font-family: &quot;Comic Sans MS&quot;;\"><font style=\"background-color: rgb(255, 156, 0);\" color=\"#00ff00\">hi</font></span></u></h3><p>hi</p><ul><li>123</li><li>456</li></ul><p>78</p><ol><li><font color=\"#00ff00\" style=\"background-color: rgb(255, 156, 0);\"><b>901</b></font></li><li>234</li></ol><p>567</p><p>nsdkjfnkjdsfn</p><p align=\"center\">하이하나는벌레새끼에요</p><p>하이하이나는벌레세끼에요.</p><p style=\"margin-left: 25px;\">드르렁드르렁</p><p>드르렁대</p><p style=\"margin-left: 25px;\" align=\"left\">예야</p><p align=\"right\">예야</p><p align=\"left\">아라라라</p><p align=\"left\"><br></p><table class=\"table table-bordered\"><tbody><tr><td>크르릉</td><td>에레레레</td></tr><tr><td>알랄랄랄</td><td align=\"center\">끼이잉</td></tr></tbody></table><p align=\"left\"><br></p><p>얼럴럴럴</p><p><a href=\"https://www.naver.com\" target=\"_blank\">네이버</a> 가자</p><p><br></p>";
            assertThat(validator.validate(new SummerNoteDTO(complexHtml))).isEmpty();
        }


        @Test
        @DisplayName("HTML 모드: style 내 악성 스크립트는 차단해야 함")
        void htmlModeAttackTest() {
            // 2. 허용되지 않은 태그 (Script)
            String scriptXss = "<div>정상</div><script>document.location='http://hacker.com'</script>";
            assertThat(validator.validate(new SummerNoteDTO(scriptXss))).isNotEmpty();

            // 3. 허용되지 않은 도메인의 Iframe

            // 4. On-속성 공격
            String onEventXss = "<img src='x' onerror='alert(1)'>";
            assertThat(validator.validate(new SummerNoteDTO(onEventXss))).isNotEmpty();

            String imgXss ="%253Cimg src=x onerror=alert(1)%253E";
            assertThat(validator.validate(new SummerNoteDTO(imgXss))).isNotEmpty();
        }

        @Test
        @DisplayName("HTML 모드: href 관련 validate 테스트")
        void aHrefRelAttackTest() {
            // 1. rel 속성 통과 
            String relAccept = "<a href=\"https://youtu.be/Rk54JNn7Qw4?si=UryeMKs3AMrFBvuQ\" rel=\"noopener noreferrer\" target=\"_blank\">11111</a>";
            assertThat(validator.validate(new SummerNoteDTO(relAccept))).isEmpty();

            // 2. rel 속성 중 통과되지 말아야 할 속성.
        }



        @Test
        void bypass_CaseInsensitive() {
            String dirty = "<a href=\"jAvAsCrIpT:alert(1)\">클릭</a>";
            assertThat(validator.validate(new SummerNoteDTO(dirty))).isNotEmpty();
        }

        @Test
        void bypass_WhitespaceInjection() {
            String dirty = "<a href=\"java\tscript:alert(1)\">클릭</a>";
            assertThat(validator.validate(new SummerNoteDTO(dirty))).isNotEmpty();
        }

        @Test
        void bypass_EntityEncoding() {
            String dirty = "<a href=\"java&#115;cript:alert(1)\">클릭</a>";
            assertThat(validator.validate(new SummerNoteDTO(dirty))).isNotEmpty();
        }

        @Test
        void bypass_CommentOrNullByte() {
            String dirty = "<a href=\"javascript/*속았지*/:alert(1)\">클릭</a>";
            assertThat(validator.validate(new SummerNoteDTO(dirty))).isNotEmpty();
        }

        @Test
        void bypass_MixedMultipleEncoding() {
            String dirty = "&#60;img src=x onerror=alert(1)&#62;";
            assertThat(validator.validate(new SummerNoteDTO(dirty))).isNotEmpty();
        }

    }
}