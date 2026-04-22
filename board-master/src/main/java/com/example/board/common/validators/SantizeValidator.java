package com.example.board.common.validators;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import org.jsoup.Jsoup;
import org.jsoup.nodes.*;
import org.jsoup.safety.Cleaner;
import org.jsoup.safety.Safelist;
import org.jsoup.select.Elements;
import org.springframework.beans.factory.annotation.Value;

import com.example.board.common.annotations.Santize;
import org.jsoup.parser.Parser;

public class SantizeValidator implements ConstraintValidator<Santize, String> {

    private Cleaner cleaner;
    private Parser parser;
    private static String iframe = "iframe";
    private int maxLength;
    @Value("${path.resource-base-url:http://localhost:8080/media-local}")
    private String resourceUrlPrefix = "http://localhost:8080/media-local";

    @Override
    public void initialize(Santize constraintAnnotation) {
        // safeList에 font, iframe, pre, hr 추가
        Safelist summerNoteSafeList = Safelist.relaxed()
            .addTags("font")
                .addAttributes("font", "color", "style", "face", "size")
                .addAttributes(":all", "style")
            .addTags("a")

                .addAttributes("a", "href", "target", "rel")

                .addAttributes("p", "align", "style")

            .addTags("table", "thead", "tbody", "tfoot", "tr", "th", "td")
                .addAttributes("table", "class", "align") 
                .addAttributes("tr", "align")
                .addAttributes("td", "rowspan", "colspan", "width", "height", "align")
                .addAttributes("th", "rowspan", "colspan", "width", "height", "align")
            
                .addTags("span")
                .addAttributes("span", "style")
        
            .addTags(iframe, "pre", "hr")
                .addAttributes(iframe, "src", "width", "height", "frameborder", "allow")
                .addAttributes(":all", "style", "class")
        .addProtocols(iframe, "src", "https", "http");
        String mode = constraintAnnotation.mode();
        this.cleaner = (mode.equals(Santize.Mode.STRICT))? new Cleaner(Safelist.none()): new Cleaner(summerNoteSafeList);
        this.parser = Parser.htmlParser().setMaxDepth(20);
        this.maxLength = constraintAnnotation.maxLength();
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        int maxAllowedDepth = 3;
        int curDepth = 0;
        if (value == null || value.isEmpty()) {
            return true;
        }
        if (value.length() > maxLength) 
            return false;
        try {
            String target = value;
            String current = value;
            for (int i = 0; i < maxAllowedDepth; i++, curDepth++) {
                target = URLDecoder.decode(current, StandardCharsets.UTF_8);
                target = Parser.unescapeEntities(target, true);
                if(target.equals(current))
                    break;
                current = target;
            }
            if(curDepth >= maxAllowedDepth) return false;
            long tagCount = target.chars().filter(ch -> ch == '<').count();
            if(tagCount > 10000) return false;
            Document doc = Jsoup.parse(value, "", parser);
            if (!target.equals(value)) {
                String lowerTarget = target.toLowerCase().replaceAll("\\s", "");
                if (lowerTarget.contains("onerror=") || lowerTarget.contains("javascript:")) {
                    return false;
                }
            }
            Elements imgs = doc.select("img");
            for (Element img : imgs) {
                String src = img.attr("src");
                if ((!src.isEmpty()) 
                    && (!src.startsWith(this.resourceUrlPrefix))) {
                    return false;
                }
            }

            return cleaner.isValid(doc);
        } catch (IllegalArgumentException e) {
            return false; 
        }
    }
}
