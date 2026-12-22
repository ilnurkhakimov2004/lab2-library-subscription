package kz.edu.web.lab2;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@WebServlet("/set-genre")
public class GenreCookieServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");
        String path = req.getContextPath().isEmpty() ? "/" : req.getContextPath();

        if ("reset".equals(action)) {
            Cookie deleteCookie = new Cookie("preferred_genre", "");
            deleteCookie.setMaxAge(0);
            deleteCookie.setPath(path);
            deleteCookie.setHttpOnly(true);
            resp.addCookie(deleteCookie);
        } else {
            String genre = req.getParameter("genre");
            if (genre != null && !genre.isBlank()) {
                String encodedGenre = URLEncoder.encode(genre, StandardCharsets.UTF_8);
                Cookie genreCookie = new Cookie("preferred_genre", encodedGenre);
                genreCookie.setMaxAge(60 * 60 * 24 * 7);
                genreCookie.setPath(path);
                genreCookie.setHttpOnly(true);
                resp.addCookie(genreCookie);
            }
        }

        resp.sendRedirect(req.getContextPath() + "/library");
    }
}
