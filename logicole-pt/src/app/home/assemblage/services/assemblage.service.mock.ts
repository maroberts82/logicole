import {Assemblage} from '../models/assemblage.model';
import {Observable, of} from 'rxjs';
import {EquipmentReportingCodeRef} from '../models/equipment-reporting-code-ref.model';
import {FundingNodeRef} from '../../finance/models/funding-node-ref.model';
import {AssociatedOrganizationRef} from '../models/associated-organization-ref.model';
import {Inventory} from '../models/inventory.model';
import {InvItemLocation} from '../../inventory/models/inv-item-location.model';
import {AssemblageFinanceData} from '../models/assemblage-finance-data.model';

export class AssemblageServiceMock {
  public selectedAssemblage: Assemblage;

  constructor() {
    this.selectedAssemblage = new Assemblage({
      id: '123',
      type: 'Non-Standard',
      description: 'description',
      identifier: '1234',
      increment: '1',
      buildControlNumber: '123',
      stockNumber: '123',
      subAssemblage: '0',
      instance: '1',
      assemblage: '123',
      operationalStatus: 'Mobility',
      equipmentReportingCodeRef: new EquipmentReportingCodeRef(),
      scope: 'Customer Owned',
      customer: 'customer',
      expenseCenter: new FundingNodeRef(),
      projectCode: 'project code',
      financeData: new AssemblageFinanceData(),
      transOrgId: 'transOrgId',
      reportToJmar: 'Y',
      warehouseLocation: 'warehouse location',
      numberRequired: '1',
      associatedOrganizationRef: new AssociatedOrganizationRef(),
      inventory: new Inventory({cycle: '30 Days', lastDate: new Date(), nextDate: new Date(), subAssemblageCount: 1}) as Inventory
    } as Assemblage);
  }

  public saveNewAssemblage(): Observable<Assemblage> {
    return of(new Assemblage());
  }

  public getAssemblageById(id: String): Observable<Assemblage> {
    return of(new Assemblage());
  }
  public getSearchResultsAndAggregationsForAssemblageCreate() {
    return of(new Assemblage);
  }

  public allowComplete(assemblageLocation: InvItemLocation, incompleteFlagWarningMessages: string[], isEquipment: boolean, massUpdate: boolean): boolean {
    return true;
  }

  public getIncompleteFlagWarningMessages(incompleteFlagWarningMessages: string[]): string {
    return '';
  }

  public isNonLogCustomer(): boolean {
    return true;
  }

  public configureMenu() {
  }
}
