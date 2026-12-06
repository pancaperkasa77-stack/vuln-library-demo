package com.pustakaku.core;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.util.ArrayList;
import java.util.List;

@Controller
public class ImportController {

    @Autowired
    private JdbcTemplate jdbc;

    @GetMapping("/books/import")
    public String importPage() {
        return "import";
    }

    @PostMapping("/books/import")
    public String importBooks(@RequestParam("file") MultipartFile file, Model model) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.parse(file.getInputStream());

        NodeList nodes = doc.getElementsByTagName("book");
        List<String> imported = new ArrayList<>();
        for (int i = 0; i < nodes.getLength(); i++) {
            Element el = (Element) nodes.item(i);
            String title = el.getElementsByTagName("title").item(0).getTextContent();
            String author = el.getElementsByTagName("author").item(0).getTextContent();
            String year = el.getElementsByTagName("year").item(0).getTextContent();
            jdbc.update("INSERT INTO books (title, author, year, cover) VALUES (?, ?, ?, ?)",
                    title, author, Integer.parseInt(year.trim()), "pragmatic.svg");
            imported.add(title);
        }
        model.addAttribute("imported", imported);
        return "import";
    }
}
