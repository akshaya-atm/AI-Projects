package com.akshaya.ai.browsersummariser;

import org.jsoup.Jsoup;

import java.io.IOException;

import junit.framework.TestCase;

public class WebScraperTest extends TestCase {

    public void testExtractTextFromDocument_prefersArticleOverBody() throws IOException {
        String html = """
                <html><body>
                <nav>Skip me</nav>
                <article><h1>Title</h1><p>Main content here.</p></article>
                <footer>Footer text</footer>
                </body></html>
                """;

        String pageText = WebScraper.extractTextFromDocument(Jsoup.parse(html));
        assertTrue(pageText.contains("Main content here"));
        assertFalse(pageText.contains("Skip me"));
        assertFalse(pageText.contains("Footer text"));
    }

    public void testExtractTextFromDocument_rejectsEmptyContent() {
        String html = "<html><body><article></article></body></html>";

        try {
            WebScraper.extractTextFromDocument(Jsoup.parse(html));
            fail("Expected IOException for empty page content");
        } catch (IOException e) {
            assertTrue(e.getMessage().contains("no extractable text"));
        }
    }
}
