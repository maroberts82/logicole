import {Observable, of} from 'rxjs';
import {AuthoritativeAssemblage} from '../models/authoritative-assemblage.model';
import {SearchCriterion} from '../../../models/search-criterion.model';
import {SearchResult} from '../../../models/search-result.model';

export class AuthoritativeAssemblageStagingApiServiceMock {
  public authoritativeAssemblage: AuthoritativeAssemblage;
  constructor() {}

  public updateAuthoritativeAssemblageToStage(): Observable<AuthoritativeAssemblage> {
      return of (new AuthoritativeAssemblage);
   }

  public getApprovedSearchResultsAndAggregations(searchCriteria: SearchCriterion[]) {
    return of (new SearchResult());
  }
}
