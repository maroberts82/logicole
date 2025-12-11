import { Injectable } from '@angular/core';
import { CustodianApiService } from './custodian-api.service';
import {BehaviorSubject, Observable} from 'rxjs';
import {Custodian} from '../models/custodian.model';
import {map, tap} from 'rxjs/operators';
import {ElementCustodianConstants} from '../constants/element-custodian.constants';
import {Note, UserProfile} from '@lc-app-models';
import {CustomerCustodian} from '../models/customer-custodian.model';
import {CustodianDropdownOption} from '../models/custodian-dropdown-option.model';
import {UserProfileRef} from '../../../../models/user-profile-ref.model';
import {Asset} from '../../asset-management/models/asset.model';
import {PermissionService} from '../../../../services/permission.service';

@Injectable()
export class CustodianService {
  public currentCustodianRecord: Custodian = new Custodian();
  public currentSubcustodianRecord: Custodian = new Custodian();

  public refreshCustodianList$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public refreshSubcustodianList$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public refreshAssignedEquipmentList$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  public editingAnyComponent: boolean = false;
  public canEditCustodian: boolean = false;

  public createCustodianElement: string = ElementCustodianConstants.ASSET_CUSTODIAN_CREATE;
  public editCustodianElement: string = ElementCustodianConstants.ASSET_CUSTODIAN_EDIT;

  public selectedSubcustodians: Array<Custodian> = [];
  public currentSubcustodianPosition: number = 0;

  constructor(public custodianApiService: CustodianApiService,
              private permissionService: PermissionService) { }

  public getCustomerCustodiansBySite(): Observable<Array<CustomerCustodian>> {
    return this.custodianApiService.getCustomerCustodiansBySite().pipe(
      map((results: Array<CustomerCustodian>) => results.map((record: CustomerCustodian) => new CustomerCustodian(record)))
    );
  }

  public getCustodianRecordById(id: string): Observable<Custodian> {
    return this.custodianApiService.getCustodianRecordById(id);
  }

  public saveCustodianInformation(custodian: Custodian) {
    return this.custodianApiService.saveCustodianInformation(custodian).pipe(
      tap(() => this.currentCustodianRecord = custodian),
      tap(() => this.refreshCustodianList$.next(true))
    );
  }

  public saveInventoryInformation(id: string, nextInventoryDate: Date) {
    return this.custodianApiService.saveInventoryInformation(id, nextInventoryDate).pipe(
      tap(() => this.refreshCustodianList$.next(true))
    );
  }

  public removeCustodianNote(id: string, noteToBeDeleted: Note): Observable<Custodian> {
    return this.custodianApiService.removeCustodianNote(id, noteToBeDeleted);
  }

  public saveCustodianNote(id: string, note: Note): Observable<Custodian> {
    return this.custodianApiService.saveCustodianNote(id, note);
  }

  public removeCustodian(id: string): Observable<boolean> {
    return this.custodianApiService.removeCustodian(id).pipe(
      tap(() => this.refreshCustodianList$.next(true))
    );
  }

  public buildCustodianDropdownOptions(custodians?: UserProfile[]): CustodianDropdownOption[] {
    const custodianProfileOptions: CustodianDropdownOption[] = [];

    custodians.forEach((custodian: UserProfile) => {
      custodianProfileOptions.push(new CustodianDropdownOption({
        id: custodian.id,
        email: custodian.email,
        phoneNumber: custodian.phoneNumbers[0].value,
        fullName: custodian.lastName + ', ' + custodian.firstName
      }));
    });
    return custodianProfileOptions;
  }

  public setNameAndContactFields(selectedCustodianProfile: CustodianDropdownOption, custodian: Custodian): Custodian {
    if (selectedCustodianProfile) {
      custodian.profileRef.id = selectedCustodianProfile.id;
      custodian.profileRef.fullName = selectedCustodianProfile.fullName ? selectedCustodianProfile.fullName : '';
      custodian.email = selectedCustodianProfile.email ? selectedCustodianProfile.email : '';
      custodian.phoneNumber = selectedCustodianProfile.phoneNumber ? selectedCustodianProfile.phoneNumber : '';
    } else {
      custodian.profileRef = new UserProfileRef();
      custodian.email = '';
      custodian.phoneNumber = '';
    }
    return custodian;
  }

  public currentSubcustodianChanged(selectedPos: number) {
    this.currentSubcustodianPosition = selectedPos;
  }

  public getAssignableEquipment(): Observable<Asset[]> {
    return this.custodianApiService.getAssignableEquipmentByCustomerId(this.currentCustodianRecord.customerRef.id);
  }

  public getAssignedEquipmentForSubcustodian(subcustodianId: string): Observable<Asset[]> {
    return this.custodianApiService.getAssignedEquipmentForSubcustodian(subcustodianId);
  }

  public saveAssignedEquipmentForSubcustodian(ids: string[], subcustodianId: string): Observable<Asset[]> {
    return this.custodianApiService.saveAssignedEquipmentForSubcustodian(ids, subcustodianId);
  }

  public checkCustodianEditPermission(): void {
    this.canEditCustodian = this.permissionService.checkElements(this.editCustodianElement);
  }
}
