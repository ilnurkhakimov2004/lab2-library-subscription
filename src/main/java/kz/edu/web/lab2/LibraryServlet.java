package kz.edu.web.lab2;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@WebServlet("/library")
public class LibraryServlet extends HttpServlet {

    @Override
    @SuppressWarnings("unchecked")
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("studentName") == null) {
            resp.sendRedirect(req.getContextPath() + "/login.html");
            return;
        }

        String action = req.getParameter("action");
        String bookId = req.getParameter("bookId");

        Map<String, BookItem> fund = (Map<String, BookItem>) getServletContext().getAttribute("libraryFund");
        List<String> borrowedBooks = (List<String>) session.getAttribute("borrowedBooks");

        if (fund != null && bookId != null && fund.containsKey(bookId)) {
            BookItem book = fund.get(bookId);

            if ("borrow".equals(action) && !borrowedBooks.contains(bookId)) {
                int remaining = book.getAvailableCopies().updateAndGet(c -> c > 0 ? c - 1 : -1);
                if (remaining >= 0) {
                    borrowedBooks.add(bookId);
                } else {
                    book.getAvailableCopies().set(0);
                }
            } else if ("return".equals(action) && borrowedBooks.remove(bookId)) {
                book.getAvailableCopies().incrementAndGet();
            }
        }

        resp.sendRedirect(req.getContextPath() + "/library");
    }

    @Override
    @SuppressWarnings("unchecked")
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("studentName") == null) {
            resp.sendRedirect(req.getContextPath() + "/login.html");
            return;
        }

        String studentName = (String) session.getAttribute("studentName");
        List<String> borrowedBooks = (List<String>) session.getAttribute("borrowedBooks");
        Map<String, BookItem> fund = (Map<String, BookItem>) getServletContext().getAttribute("libraryFund");

        String preferredGenre = "Все жанры";
        Cookie[] cookies = req.getCookies();
        if (cookies != null) {
            for (Cookie c : cookies) {
                if ("preferred_genre".equals(c.getName())) {
                    preferredGenre = URLDecoder.decode(c.getValue(), StandardCharsets.UTF_8);
                    break;
                }
            }
        }

        resp.setContentType("text/html; charset=UTF-8");
        try (PrintWriter out = resp.getWriter()) {
            out.println("<!DOCTYPE html><html lang='ru'><head><meta charset='UTF-8'>");
            out.println("<title>Читательский абонемент</title>");
            out.println("<style>");
            out.println("body { font-family: 'Segoe UI', Arial, sans-serif; max-width: 900px; margin: 30px auto; padding: 0 20px; }");
            out.println(".panel { background: #f6f8fa; border: 1px solid #d0d7de; border-radius: 8px; padding: 16px; margin-bottom: 20px; }");
            out.println("table { width: 100%; border-collapse: collapse; margin-top: 10px; }");
            out.println("th, td { border: 1px solid #d0d7de; padding: 10px; text-align: left; }");
            out.println("th { background: #eaeef2; }");
            out.println(".highlight { background-color: #fff8c5; }");
            out.println("button { padding: 6px 12px; border: none; border-radius: 5px; cursor: pointer; color: #fff; background: #2da44e; }");
            out.println("button.btn-return { background: #cf222e; }");
            out.println("button.btn-secondary { background: #57606a; }");
            out.println("button:disabled { background: #8c959f; cursor: not-allowed; }");
            out.println("</style></head><body>");

            out.println("<h1>Библиотечный абонемент студента</h1>");
            out.println("<div class='panel'>");
            out.println("<p><b>Читатель (HttpSession):</b> " + escapeHtml(studentName) + " | <b>JSESSIONID:</b> <code>" + session.getId() + "</code></p>");
            out.println("<p><b>Предпочитаемый жанр (Cookie):</b> <b>" + escapeHtml(preferredGenre) + "</b></p>");

            out.println("<form action='set-genre' method='POST' style='display:inline-block; margin-right: 10px;'>");
            out.println("<select name='genre' style='padding: 5px;'>");
            for (String g : List.of("Все жанры", "Программирование", "Сети и БД", "ИИ и Анализ")) {
                String selected = g.equals(preferredGenre) ? "selected" : "";
                out.println("<option value='" + g + "' " + selected + ">" + g + "</option>");
            }
            out.println("</select> <button type='submit' class='btn-secondary'>Сохранить жанр в Cookie</button></form>");

            out.println("<form action='set-genre' method='POST' style='display:inline-block;'>");
            out.println("<input type='hidden' name='action' value='reset'>");
            out.println("<button type='submit' class='btn-return'>Сбросить Cookie (maxAge=0)</button></form>");
            out.println("<p style='margin-top:12px;'><a href='logout'>Завершить сеанс (session.invalidate)</a></p>");
            out.println("</div>");

            out.println("<h2>Каталог книг в фонде библиотеки (ServletContext)</h2>");
            out.println("<table><tr><th>Название</th><th>Автор</th><th>Жанр</th><th>Остаток в фонде</th><th>Действие</th></tr>");
            for (BookItem book : fund.values()) {
                boolean isPreferred = book.getGenre().equals(preferredGenre);
                boolean alreadyBorrowed = borrowedBooks.contains(book.getId());
                int copies = book.getAvailableCopies().get();

                out.println("<tr class='" + (isPreferred ? "highlight" : "") + "'>");
                out.println("<td>" + escapeHtml(book.getTitle()) + (isPreferred ? " ★" : "") + "</td>");
                out.println("<td>" + escapeHtml(book.getAuthor()) + "</td>");
                out.println("<td>" + escapeHtml(book.getGenre()) + "</td>");
                out.println("<td><b>" + copies + " шт.</b></td>");
                out.println("<td>");
                if (alreadyBorrowed) {
                    out.println("<span style='color:#116329; font-weight:600;'>Уже на руках</span>");
                } else {
                    out.println("<form action='library' method='POST' style='margin:0;'>");
                    out.println("<input type='hidden' name='action' value='borrow'>");
                    out.println("<input type='hidden' name='bookId' value='" + book.getId() + "'>");
                    out.println("<button type='submit' " + (copies == 0 ? "disabled" : "") + ">Взять на дом</button>");
                    out.println("</form>");
                }
                out.println("</td></tr>");
            }
            out.println("</table>");

            out.println("<h2>Книги на руках в текущей сессии (" + borrowedBooks.size() + " шт.)</h2>");
            if (borrowedBooks.isEmpty()) {
                out.println("<p>Вы пока не взяли ни одной книги.</p>");
            } else {
                out.println("<table><tr><th>Название</th><th>Автор</th><th>Возврат</th></tr>");
                for (String id : borrowedBooks) {
                    BookItem b = fund.get(id);
                    if (b != null) {
                        out.println("<tr><td>" + escapeHtml(b.getTitle()) + "</td><td>" + escapeHtml(b.getAuthor()) + "</td>");
                        out.println("<td><form action='library' method='POST' style='margin:0;'>");
                        out.println("<input type='hidden' name='action' value='return'>");
                        out.println("<input type='hidden' name='bookId' value='" + b.getId() + "'>");
                        out.println("<button type='submit' class='btn-return'>Сдать книгу</button></form></td></tr>");
                    }
                }
                out.println("</table>");
            }

            out.println("</body></html>");
        }
    }

    private String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
