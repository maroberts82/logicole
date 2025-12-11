import {EnterpriseSourceSummary} from '../models/enterprise-source-summary.model';
import {Observable, of} from 'rxjs';
import {EnterpriseSourcing} from '../../models/enterprise-sourcing.model';

export class EnterpriseSourcingServiceMock {
  public selectedEnterpriseSourceSearchSummaries: Array<EnterpriseSourceSummary> = [];
  public selectedItem: EnterpriseSourcing = new EnterpriseSourcing();

  constructor() {}

  public displaySingleItem(enterpriseSourceSummary: EnterpriseSourceSummary): void {
    this.selectedEnterpriseSourceSearchSummaries = [];
  }

  public getEnterpriseSourceSearchResultsAndAggregations(id: string) {
    return new EnterpriseSourcing();
  }

  public getEnterpriseSourcingById(id: string) {
    return new EnterpriseSourcing();
  }

  public getEnterpriseSourcingByItemId(itemId: string) {
    return new EnterpriseSourcing();
  }

  public getSelectedEnterpriseSourcingsByIds(id: string) {
    return {};
  }

  public populateSelectedEnterpriseSourcing(id: string): Observable<void> {
    return of();
  }

  public get currentEnterpriseSourcing(): EnterpriseSourcing {
    return new EnterpriseSourcing();
  }

  public clearState(): void {
  }

  public getPackageUnitList() {
  }

  public updateEnterpriseSourcing(id: string) {
    return new EnterpriseSourcing();
  }

  public selectedDetailChanged(id: string) {
  }
}
