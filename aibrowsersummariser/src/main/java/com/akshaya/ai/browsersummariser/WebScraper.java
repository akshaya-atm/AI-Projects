package com.akshaya.ai.browsersummariser;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.IOException;

public class WebScraper {

    public String extractPageText(String websiteUrl) throws IOException {
        Document document = Jsoup.connect(websiteUrl).get();
        return extractTextFromDocument(document);
    }

    static String extractTextFromDocument(Document document) throws IOException {
        try {
            System.out.println("Extracting text from website...");
            Elements contentRoot = document.select("body");
            if (contentRoot.isEmpty()) {
                throw new IOException("No readable content found on page");
            }
            StringBuilder content = new StringBuilder();
            for (Element element : contentRoot) {
                element.select("nav, footer, script, style, img, input").remove();
                content.append(element.text()).append("\n");
            }

            if (content.isEmpty()) {
                throw new IOException("Page contained no extractable text");
            }
            return content.toString();
        } catch (IOException e) {
            throw new IOException("Error extracting text from document: " + e.getMessage());
        }
    }
}
