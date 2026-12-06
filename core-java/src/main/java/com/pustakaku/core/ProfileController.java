package com.pustakaku.core;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpSession;
import java.util.Map;

@Controller
public class ProfileController {

    @Autowired
    private JdbcTemplate jdbc;

    @GetMapping("/profile")
    public String profile(@RequestParam(required = false) Integer id,
                          HttpSession session, Model model) {
        if (id == null) {
            Object user = session.getAttribute("user");
            if (user == null) {
                return "redirect:/login";
            }
            id = jdbc.queryForObject("SELECT id FROM members WHERE username = ?",
                    Integer.class, user.toString());
            return "redirect:/profile?id=" + id;
        }
        Map<String, Object> member = jdbc.queryForMap("SELECT * FROM members WHERE id = ?", id);
        model.addAttribute("member", member);
        return "profile";
    }
}
