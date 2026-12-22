package kz.edu.web.lab2;

import jakarta.servlet.ServletContext;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        String studentName = req.getParameter("studentName");

        if (studentName == null || studentName.isBlank()) {
            resp.sendRedirect(req.getContextPath() + "/login.html");
            return;
        }

        // 1. Защита от Session Fixation: уничтожаем старую сессию и создаем новую (меняется JSESSIONID)
        HttpSession oldSession = req.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate();
        }
        HttpSession session = req.getSession(true);
        session.setAttribute("studentName", studentName.trim());
        session.setAttribute("borrowedBooks", new ArrayList<String>());

        // 2. Потокобезопасная инициализация библиотечного фонда в ServletContext
        ServletContext ctx = getServletContext();
        synchronized (ctx) {
            if (ctx.getAttribute("libraryFund") == null) {
                Map<String, BookItem> fund = new ConcurrentHashMap<>();
                fund.put("B1", new BookItem("B1", "Изучаем Java EE", "Себастьян Дашнер", "Программирование", 3));
                fund.put("B2", new BookItem("B2", "Чистая архитектура", "Роберт Мартин", "Программирование", 2));
                fund.put("B3", new BookItem("B3", "Компьютерные сети", "Эндрю Таненбаум", "Сети и БД", 4));
                fund.put("B4", new BookItem("B4", "Проектирование баз данных", "Кристофер Дейт", "Сети и БД", 1));
                fund.put("B5", new BookItem("B5", "Искусственный интеллект", "Стюарт Рассел", "ИИ и Анализ", 2));
                ctx.setAttribute("libraryFund", fund);
            }
        }

        // 3. Паттерн PRG: внешний редирект на страницу абонемента
        resp.sendRedirect(req.getContextPath() + "/library");
    }
}
