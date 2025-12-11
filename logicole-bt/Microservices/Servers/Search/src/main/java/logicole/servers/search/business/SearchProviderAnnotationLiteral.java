package logicole.servers.search.business;

import logicole.common.datamodels.search.request.ESearchProvider;

import javax.enterprise.util.AnnotationLiteral;

/**
 * Class used to inject the correct search provider based on annotation.
 * To create a provider:
 * 1. Add to SearchProvider enum.
 * 2. Create provider class that implements ISearchProvider.
 * 3. Annotate provider implementation using new SearchProvider enum type. e.g.
 *
 * @Dependent
 * @SearchProviderType(SearchProvider.ELASTIC)
 */
public class SearchProviderAnnotationLiteral extends AnnotationLiteral<SearchProviderType> implements SearchProviderType {

    private static final long serialVersionUID = 1904045538747454833L;
    private ESearchProvider value;

    private SearchProviderAnnotationLiteral(ESearchProvider value) {
        this.value = value;
    }

    @Override
    public ESearchProvider value() {
        return value;
    }

    public static SearchProviderAnnotationLiteral searchProvider(ESearchProvider value) {
        return new SearchProviderAnnotationLiteral(value);
    }
}
