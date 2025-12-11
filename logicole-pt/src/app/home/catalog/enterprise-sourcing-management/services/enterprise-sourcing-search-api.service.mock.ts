import {Injectable} from '@angular/core';
import {Observable, of} from 'rxjs';
import {SearchInput} from '../../../../models/search-input.model';
import {EnterpriseSourcing} from '../../models/enterprise-sourcing.model';
import {EnterpriseSourceSummary} from '../models/enterprise-source-summary.model';
import {PackageUnit} from '../../../abi-search/models/package-unit.model';

@Injectable()
export class EnterpriseSourcingSearchApiServiceMock {

  public getEnterpriseSourceSearchResultsAndAggregations(searchInput: SearchInput) {
    return of([new EnterpriseSourceSummary()]);
  }

  public getEnterpriseSourcingById(id: string) {
    return of(new EnterpriseSourcing());
  }

  public getEnterpriseSourcingByItemId(itemId: string) {
    return of([new EnterpriseSourceSummary()]);
  }

  public getPackageUnitList() {
    return of([new PackageUnit()]);
  }

  public updateEnterpriseSourcing(enterpriseSourcing: EnterpriseSourcing) {
    return of(new EnterpriseSourcing());
  }
}
