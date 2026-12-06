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

import java.util.List;
import java.util.Map;

@Controller
public class BookController {

    private static final Logger log = LogManager.getLogger(BookController.class);

    @Autowired
    private JdbcTemplate jdbc;

    @GetMapping("/books")
    public String search(@RequestParam(defaultValue = "") String q,
                         @RequestParam(defaultValue = "title") String sort,
                         @RequestHeader(value = "User-Agent", defaultValue = "") String userAgent,
                         Model model) {
        log.info("Pencarian buku: " + q + " | UA: " + userAgent);

        String column;
        String sql;
        switch (sort) {
            case "author":
                column = "author";
                sql = "SELECT id, title, author, year, cover FROM books WHERE title LIKE ? ORDER BY author";
                break;
            case "year":
                column = "year";
                sql = "SELECT id, title, author, year, cover FROM books WHERE title LIKE ? ORDER BY year";
                break;
            default:
                column = "title";
                sql = "SELECT id, title, author, year, cover FROM books WHERE title LIKE ? ORDER BY title";
        }
        List<Map<String, Object>> books = jdbc.queryForList(sql, "%" + q + "%");

        model.addAttribute("q", q);
        model.addAttribute("sort", column);
        model.addAttribute("books", books);
        return "books";
    }

    @GetMapping("/books/{id}")
    public String detail(@PathVariable int id, Model model) {
        Map<String, Object> book = jdbc.queryForMap("SELECT * FROM books WHERE id = ?", id);
        model.addAttribute("book", book);
        model.addAttribute("reviews",
                jdbc.queryForList("SELECT * FROM reviews WHERE book_id = ? ORDER BY id DESC", id));
        return "book";
    }
}
