package edu.university.helpdesk.web;

import java.io.IOException;
import java.util.UUID;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * BL-51 (#51): gives every request an ID, puts it into the log context ({@code requestId}) and returns it
 * in the {@code X-Request-Id} header, so that a log line can be matched to a request.
 *
 * <p>Safe logging: the request line contains only method, path, status and duration. It never contains
 * the query string, parameters, headers, the body or the user name.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
class RequestIdFilter extends OncePerRequestFilter {

    static final String HEADER = "X-Request-Id";
    static final String MDC_KEY = "requestId";

    /** An ID sent by the client is used only in this form, so it cannot add lines or text to the log. */
    private static final Pattern SAFE_ID = Pattern.compile("[A-Za-z0-9-]{1,64}");

    private static final Logger log = LoggerFactory.getLogger(RequestIdFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String requestId = requestIdOf(request);
        long start = System.nanoTime();
        MDC.put(MDC_KEY, requestId);
        response.setHeader(HEADER, requestId);
        try {
            chain.doFilter(request, response);
            if (isLogged(request)) {
                log.info("request method={} path={} status={} durationMs={}", request.getMethod(),
                        request.getRequestURI(), response.getStatus(), (System.nanoTime() - start) / 1_000_000);
            }
        } catch (ServletException | IOException | RuntimeException ex) {
            // Only the exception type: the message of an exception can contain data of the request.
            log.error("request failed method={} path={} error={}", request.getMethod(), request.getRequestURI(),
                    ex.getClass().getName());
            throw ex;
        } finally {
            MDC.remove(MDC_KEY);
        }
    }

    private static String requestIdOf(HttpServletRequest request) {
        String sent = request.getHeader(HEADER);
        return sent != null && SAFE_ID.matcher(sent).matches() ? sent : UUID.randomUUID().toString();
    }

    /** Health checks and static files arrive every few seconds and would hide the useful lines. */
    private static boolean isLogged(HttpServletRequest request) {
        String path = request.getRequestURI();
        return !path.startsWith("/actuator/") && !path.startsWith("/css/");
    }
}
