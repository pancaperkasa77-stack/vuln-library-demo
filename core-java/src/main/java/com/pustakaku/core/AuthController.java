package com.pustakaku.core;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpSession;
import java.math.BigInteger;
import java.security.MessageDigest;
import java.util.List;
import java.util.Map;

@Controller
public class AuthController {

    @Autowired
    private JdbcTemplate jdbc;

    @GetMapping({"/", "/login"})
    public String loginPage(@RequestParam(defaultValue = "/books") String next, Model model) {
        model.addAttribute("next", next);
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        @RequestParam(defaultValue = "/books") String next,
                        HttpSession session, Model model) throws Exception {
        String sql = "SELECT * FROM users WHERE username = '" + username
                + "' AND password = '" + md5(password) + "'";
        List<Map<String, Object>> rows = jdbc.queryForList(sql);

        if (!rows.isEmpty()) {
            session.setAttribute("user", rows.get(0).get("USERNAME"));
            return "redirect:" + next;
        }
        model.addAttribute("error", "Invalid username or password");
        model.addAttribute("next", next);
        return "login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    static String md5(String input) throws Exception {
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] digest = md.digest(input.getBytes("UTF-8"));
        return String.format("%032x", new BigInteger(1, digest));
    }
}
