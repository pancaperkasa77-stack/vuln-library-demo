package com.pustakaku.core;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Controller
public class BookController {

    private static final Logger log = LogManager.getLogger(BookController.class);
    private static final Set<String> SORT_COLUMNS =
            new HashSet<>(Arrays.asList("title", "author", "year"));

    @Autowired
    private JdbcTemplate jdbc;

    @GetMapping("/books")
    public String search(@RequestParam(defaultValue = "") String q,
                         @RequestParam(defaultValue = "title") String sort,
                         @RequestHeader(value = "User-Agent", defaultValue = "") String userAgent,
                         Model model) {
        log.info("Pencarian buku: " + q + " | UA: " + userAgent);

        String orderBy = SORT_COLUMNS.contains(sort) ? sort : "title";

        String sql = "SELECT id, title, author, year, cover FROM books WHERE title LIKE '%"
                + q + "%' ORDER BY " + orderBy;
        List<Map<String, Object>> books = jdbc.queryForList(sql);

        model.addAttribute("q", q);
        model.addAttribute("sort", orderBy);
        model.addAttribute("books", books);
        return "books";
    }

    @GetMapping("/books/{id}")
    public String detail(@PathVariable String id, Model model) {
        Map<String, Object> book = jdbc.queryForMap("SELECT * FROM books WHERE id = " + id);
        model.addAttribute("book", book);
        model.addAttribute("reviews",
                jdbc.queryForList("SELECT * FROM reviews WHERE book_id = " + id + " ORDER BY id DESC"));
        return "book";
    }
}
