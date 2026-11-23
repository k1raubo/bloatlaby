package pl.edu.pg.eti.kask.pzw.view;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Locale;
import java.util.ResourceBundle;

/**
 * Error page for the 403 status. It is a plain servlet, because it is also shown when a Faces request is being processed
 * and a nested Faces request would replace its context.
 */
@WebServlet("/error/forbidden")
public class ForbiddenPageServlet extends HttpServlet {

    private static final String BUNDLE = "pl.edu.pg.eti.kask.pzw.i18n.messages";

    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Locale locale = request.getLocale();
        ResourceBundle messages = ResourceBundle.getBundle(BUNDLE, locale,
                ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_DEFAULT));
        String context = request.getContextPath();
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("text/html");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("""
                <!DOCTYPE html>
                <html lang="%1$s">
                <head>
                    <meta charset="UTF-8"/>
                    <meta name="viewport" content="width=device-width, initial-scale=1"/>
                    <title>%2$s</title>
                    <link rel="stylesheet" href="%5$s/jakarta.faces.resource/style.css.xhtml?ln=css"/>
                </head>
                <body>
                    <main class="content">
                        <h1>%2$s</h1>
                        <p>%3$s</p>
                        <p><a class="button" href="%5$s/district/district_list.xhtml">%4$s</a></p>
                    </main>
                </body>
                </html>
                """.formatted(messages.getLocale().getLanguage().isEmpty() ? "en" : messages.getLocale().getLanguage(),
                messages.getString("error.forbidden.title"), messages.getString("error.forbidden.text"),
                messages.getString("error.back"), context));
    }

}
