package gambol.api;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

/**
 * Activates Jakarta REST, with all resources under /rs
 */
@ApplicationPath("/rs")
public class JaxRsActivator extends Application {    
}
