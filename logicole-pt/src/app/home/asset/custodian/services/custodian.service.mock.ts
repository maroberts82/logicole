import {Observable, of} from 'rxjs';
import {Custodian} from '../models/custodian.model';
import {UserProfile} from '@lc-app-models';
import {CustomerCustodian} from '../models/customer-custodian.model';
import {ElementCustodianConstants} from '../constants/element-custodian.constants';
import {CustodianDropdownOption} from '../models/custodian-dropdown-option.model';
import {Asset} from '../../asset-management/models/asset.model';

export class CustodianServiceMock {
  public currentCustodianRecord: Custodian = new Custodian();
  public currentSubcustodianRecord: Custodian = new Custodian();

  public editingAnyComponent: boolean = false;
  public canEditCustodian: boolean = false;

  public createCustodianElement: string = ElementCustodianConstants.ASSET_CUSTODIAN_CREATE;
  public editCustodianElement: string = ElementCustodianConstants.ASSET_CUSTODIAN_EDIT;

  constructor() {
  }

  public getCustodianRecordById(id: string): Observable<Custodian> {
    return of(new Custodian());
  }

  public getCustomerCustodiansBySite(): Observable<Array<CustomerCustodian>> {
    return of([]);
  }

  public buildCustodianDropdownOptions(custodians?: UserProfile[]): CustodianDropdownOption[] {
    return [];
  }

  public setNameAndContactFields(selectedCustodianProfile: CustodianDropdownOption, custodian: Custodian): Custodian {
    return new Custodian();
  }

  public getAssignedEquipmentForSubcustodian(subcustodianId: string): Observable<Asset[]> {
    return of([]);
  }

  public checkCustodianEditPermission(): void {
    this.canEditCustodian = false;
  }
}
