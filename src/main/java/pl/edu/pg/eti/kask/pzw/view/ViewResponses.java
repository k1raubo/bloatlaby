package pl.edu.pg.eti.kask.pzw.view;

import jakarta.faces.context.FacesContext;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Optional;
import java.util.UUID;

/**
 * Helpers shared by view beans.
 */
public final class ViewResponses {

    private ViewResponses() {
    }

    /**
     * @param id identifier passed as a view parameter
     * @return parsed identifier or empty if it is missing or malformed
     */
    public static Optional<UUID> parseId(String id) {
        try {
            return id == null ? Optional.empty() : Optional.of(UUID.fromString(id));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    /**
     * Ends rendering of the current view with the 404 Not Found status.
     */
    public static void notFound() {
        sendError(404, "Requested resource does not exist");
    }

    /**
     * Ends rendering of the current view with the 403 Forbidden status.
     */
    public static void forbidden() {
        sendError(403, "Access to this resource is forbidden");
    }

    /**
     * @param key key in the message bundle
     * @return text in the language of the current view
     */
    public static String message(String key) {
        FacesContext context = FacesContext.getCurrentInstance();
        return context.getApplication().getResourceBundle(context, "msg").getString(key);
    }

    private static void sendError(int status, String message) {
        FacesContext context = FacesContext.getCurrentInstance();
        try {
            context.getExternalContext().responseSendError(status, message);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        context.responseComplete();
    }

}
