package pl.edu.pg.eti.kask.pzw.logging;

import jakarta.annotation.Priority;
import jakarta.inject.Inject;
import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.Interceptor;
import jakarta.interceptor.InvocationContext;
import jakarta.security.enterprise.SecurityContext;
import pl.edu.pg.eti.kask.pzw.permit.entity.Permit;

import java.io.Serializable;
import java.security.Principal;
import java.util.logging.Logger;

/**
 * Logs who performed which operation on which resource. Only completed operations are logged, a rejected one throws an
 * exception before the log entry is written.
 */
@LogOperation
@Interceptor
@Priority(Interceptor.Priority.APPLICATION)
public class LogOperationInterceptor implements Serializable {

    private static final Logger LOGGER = Logger.getLogger(LogOperationInterceptor.class.getName());

    @Inject
    private SecurityContext securityContext;

    @AroundInvoke
    public Object log(InvocationContext invocation) throws Exception {
        Object result = invocation.proceed();
        Principal caller = securityContext.getCallerPrincipal();
        LOGGER.info("user=%s operation=%s resource=%s".formatted(caller == null ? "anonymous" : caller.getName(),
                invocation.getMethod().getAnnotation(LogOperation.class).value(),
                resourceId(invocation.getParameters()[0])));
        return result;
    }

    private static Object resourceId(Object parameter) {
        return parameter instanceof Permit permit ? permit.getId() : parameter;
    }

}
