package logicole.servers.search.business;

import logicole.common.datamodels.search.request.ESearchProvider;

import javax.inject.Qualifier;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.*;

/**
 * Annotation used to identify specific provider implementation of ISearchProvider
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({TYPE, METHOD, FIELD, PARAMETER})
@Qualifier
public @interface SearchProviderType {
    ESearchProvider value();
}
