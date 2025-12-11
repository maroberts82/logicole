import {Observable, of} from 'rxjs';
import {SearchInput} from '../../../../models/search-input.model';
import {SearchResult} from '../../../../models/search-result.model';
import {ArchiveOrganization} from '../models/archive-models/archive-organization.model';

export class LegacyDmlssHistoryServiceMock {
  public getMaterialManagementHistorySearchResults(searchInput: SearchInput) {
    return of(new SearchResult());
  }

  public getArchiveOrganizationByIdentifier(identifier: string): Observable<ArchiveOrganization>  {
    return of(new ArchiveOrganization());
  }

  public getArchiveOrgDisplayName(){
    return "";
  }
}
