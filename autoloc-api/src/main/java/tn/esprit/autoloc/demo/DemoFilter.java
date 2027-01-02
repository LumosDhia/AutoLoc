package tn.esprit.autoloc.demo;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;

/**
 * Rattache la requête à la base du visiteur (cookie). {@code /demo/session} ouvre la base au
 * besoin et sert aussi de signal de présence.
 */
@Component
@Profile("demo")
public class DemoFilter extends OncePerRequestFilter {

    private static final String COOKIE = "autoloc_demo";
    private static final int MAX_BODY = 16 * 1024;

    private final DemoSessions sessions;
    private final int maxWrites;

    public DemoFilter(DemoSessions sessions, @Value("${autoloc.demo.max-writes}") int maxWrites) {
        this.sessions = sessions;
        this.maxWrites = maxWrites;
    }

    /** Les fichiers de l'interface ne touchent pas à la base. */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        return path.equals("/") || path.matches(".*\\.(html|css|js|svg|ico|png|woff2)$");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        boolean write = !request.getMethod().equals("GET") && !request.getMethod().equals("HEAD");
        boolean status = request.getServletPath().equals("/demo/session");
        DemoSessions.Session session = sessions.find(cookie(request));
        boolean fresh = session == null;

        if (fresh) {
            // Une écriture ne doit pas repartir en silence sur une base neuve.
            if (write && !status) {
                error(response, 409, "Your demo data expired. Reload the page to get a fresh copy.");
                return;
            }
            session = sessions.create(request.getRemoteAddr());
            if (session == null) {
                error(response, 503, "The demo is full right now. Please try again in a few minutes.");
                return;
            }
            response.addHeader("Set-Cookie", ResponseCookie.from(COOKIE, session.id())
                    .httpOnly(true).sameSite("Lax").secure(request.isSecure())
                    .path(request.getContextPath()).build().toString());
        }

        if (status) {
            response.setContentType("application/json");
            response.setHeader("Cache-Control", "no-store");
            response.getWriter().printf("{\"fresh\":%b,\"secondsLeft\":%d,\"idleMinutes\":%d}",
                    fresh, sessions.secondsLeft(session), sessions.idleMinutes());
            return;
        }

        if (write) {
            if (request.getContentLengthLong() > MAX_BODY || ++session.writes > maxWrites) {
                error(response, 429, "Demo limit reached for this session.");
                return;
            }
        }

        DemoConfig.CURRENT.set(session.id());
        try {
            chain.doFilter(request, response);
        } finally {
            DemoConfig.CURRENT.remove();
        }
    }

    private static String cookie(HttpServletRequest request) {
        if (request.getCookies() == null) {
            return null;
        }
        return Arrays.stream(request.getCookies()).filter(c -> c.getName().equals(COOKIE))
                .map(Cookie::getValue).findFirst().orElse(null);
    }

    private static void error(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.getWriter().printf("{\"statut\":%d,\"message\":\"%s\"}", status, message);
    }
}
