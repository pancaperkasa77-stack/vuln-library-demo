package com.pustakaku.core;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpSession;

@Controller
public class ReviewController {

    @Autowired
    private JdbcTemplate jdbc;

    @PostMapping("/books/{id}/reviews")
    public String addReview(@PathVariable String id,
                            @RequestParam String rating,
                            @RequestParam String comment,
                            HttpSession session) {
        Object user = session.getAttribute("user");
        String username = user != null ? user.toString() : "guest";

        jdbc.update("INSERT INTO reviews (book_id, username, rating, comment) VALUES ("
                + id + ", '" + username + "', " + rating + ", '" + comment + "')");
        return "redirect:/books/" + id;
    }
}
