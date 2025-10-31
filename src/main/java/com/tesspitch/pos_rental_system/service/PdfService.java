package com.tesspitch.pos_rental_system.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.xhtmlrenderer.pdf.ITextRenderer;

import java.io.OutputStream;
import java.util.Map;

@Service
public class PdfService {
    private static final Logger logger = LoggerFactory.getLogger(PdfService.class);
    private final SpringTemplateEngine templateEngine;

    public PdfService(SpringTemplateEngine templateEngine) {
        this.templateEngine = templateEngine;
    }

    /**
     * Render a Thymeleaf template to PDF and write to the provided OutputStream.
     * Template should be a Thymeleaf template name (without .html).
     */
    public void renderTemplateToPdf(String templateName, Map<String, Object> variables, OutputStream output) throws Exception {
        Context ctx = new Context();
        if (variables != null) ctx.setVariables(variables);

        String html;
        try {
            html = templateEngine.process(templateName, ctx);
        } catch (org.thymeleaf.exceptions.TemplateInputException tie) {
            logger.error("Template parsing error for {}: {}", templateName, tie.getMessage(), tie);
            throw tie;
        }
        // Flying Saucer expects well-formed XHTML. Our Thymeleaf templates are HTML5 but usually fine.
        ITextRenderer renderer = new ITextRenderer();
        // try to set a base url so static resources (css/images) can be resolved when rendering
        String baseUrl = null;
        try {
            java.net.URL staticRes = Thread.currentThread().getContextClassLoader().getResource("static");
            if (staticRes != null) baseUrl = staticRes.toString();
        } catch (Exception e) {
            // ignore
        }
        if (baseUrl != null) {
            logger.debug("PdfService using baseUrl={}", baseUrl);
        }
        // register fonts from classpath:/static/fonts if any (helps with non-latin scripts like Thai)
        try {
            java.net.URL fontsUrl = Thread.currentThread().getContextClassLoader().getResource("static/fonts");
            if (fontsUrl != null) {
                java.io.File fontsDir = new java.io.File(fontsUrl.toURI());
                if (fontsDir.exists() && fontsDir.isDirectory()) {
                    for (java.io.File f : fontsDir.listFiles((dir, name) -> name.toLowerCase().endsWith(".ttf") || name.toLowerCase().endsWith(".otf"))) {
                        try {
                            logger.debug("Registering font for PDF: {}", f.getAbsolutePath());
                            renderer.getFontResolver().addFont(f.getAbsolutePath(), com.lowagie.text.pdf.BaseFont.IDENTITY_H, com.lowagie.text.pdf.BaseFont.EMBEDDED);
                        } catch (Exception fe) {
                            logger.warn("Failed to register font {}: {}", f.getAbsolutePath(), fe.getMessage());
                        }
                    }
                }
            }
        } catch (Exception e) {
            // font registration best-effort
            logger.debug("No custom fonts registered for PDF: {}", e.getMessage());
        }
        // ensure UTF-8
        renderer.getSharedContext().setReplacedElementFactory(renderer.getSharedContext().getReplacedElementFactory());
    if (baseUrl != null) renderer.setDocumentFromString(html, baseUrl);
    else renderer.setDocumentFromString(html);
        renderer.layout();
        renderer.createPDF(output);
        output.flush();
    }

    /**
     * Process a Thymeleaf template to HTML string for debugging or preview.
     */
    public String processTemplateToString(String templateName, Map<String, Object> variables) {
        Context ctx = new Context();
        if (variables != null) ctx.setVariables(variables);
        return templateEngine.process(templateName, ctx);
    }
}
