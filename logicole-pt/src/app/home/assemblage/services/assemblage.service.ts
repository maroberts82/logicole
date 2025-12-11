import {Injectable} from '@angular/core';
import {Assemblage} from '../models/assemblage.model';
import {AuthoritativeAssemblage} from '../models/authoritative-assemblage.model';
import {BehaviorSubject, Observable} from 'rxjs';
import {AssemblageApiService} from './assemblage-api.service';
import {AssemblageItem} from '../models/assemblage-item.model';
import {AuthoritativeAssemblageProduct} from '../models/authoritative-assemblage-product.model';
import {LoginService, MainNavService, ProfileService} from '@lc-services/*';
import {InvItemLocation} from '../../inventory/models/inv-item-location.model';
import {UtilService} from '../../../services/util.service';
import {InvRecord} from '../../inventory/models/inv-record.model';
import {AssemblageBusinessEventInfo} from '../models/assemblage-business-event-info.model';
import {BusinessEventTypeAssemblageEnum} from '../constants/business-event-type-assemblage.enum';
import {AssemblageItemExpirationType} from '../constants/assemblage-item-expiration-type.enum';
import {PermissionService} from '../../../services/permission.service';
import {RouteAssemblageConstants} from '../constants/route-assemblage.constants';
import {NavigationConstants} from '@lc-constants/*';

@Injectable({
  providedIn: 'root'
})
export class AssemblageService {

  public isEditingDisabled: boolean = false;
  public allAssemblageSearchSummaries: Array<Assemblage> = [];
  public displayAssemblageSearchSummaries: Array<Assemblage> = [];
  public allMassUpdateAssemblageSearchSummaries: Array<Assemblage> = [];
  public displayMassUpdateAssemblageSearchSummaries: Array<Assemblage> = [];
  public allAuthoritativeAssemblageSearchSummaries: Array<AuthoritativeAssemblage> = [];
  public displayedAssemblageSearchSummaries: Array<AuthoritativeAssemblage> = [];
  public allAssemblageItemSearchSummaries: Array<AssemblageItem> = [];
  public displayedAssemblageItemSearchSummaries: Array<AssemblageItem> = [];
  public allAuthoritativeAssemblageProductSearchSummaries: Array<AuthoritativeAssemblageProduct> = [];
  public displayedAuthoritativeAssemblageProductSearchSummaries: Array<AuthoritativeAssemblageProduct> = [];
  public allAssemblageInstances: Array<Assemblage> = [];
  public displayedAssemblageInstances: Array<Assemblage> = [];
  public allAssemblageLocationSearchSummaries: Array<InvItemLocation> = [];
  public displayAssemblageLocationSearchSummaries: Array<InvItemLocation> = [];
  public selectedAssemblage: Assemblage = new Assemblage();
  public refreshAssemblageManagement$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public allAssemblageFundAssociationSearchSummaries: Array<Assemblage> = [];
  public displayAssemblageFundAssociationSearchSummaries: Array<Assemblage> = [];

  constructor(
    private assemblageApiService: AssemblageApiService,
    private loginService: LoginService,
    private mainNavService: MainNavService,
    private permissionService: PermissionService,
    private profileService: ProfileService,
    private utilService: UtilService
  ) { }

  public getAssemblageForDisplay(assemblage: Assemblage): string {
    return assemblage.identifier.concat(' ').concat(assemblage.increment).concat(' ').concat(assemblage.instance).concat(' ').concat(assemblage.subAssemblage);
  }

  public getAssociatedOrganizationForDisplay(assemblage: Assemblage): string {
    return assemblage.associatedOrganizationRef.code.concat(' - ').concat(assemblage.associatedOrganizationRef.name);
  }

  public addAssemblage(assemblage: Assemblage, buildControlNumbers: Array<string>, subAssemblages: Array<AuthoritativeAssemblage>, assemblageLocations: Array<string>,
                       assemblageItems: Array<AssemblageItem>): Observable<Assemblage> {
    return this.assemblageApiService.addAssemblage(assemblage, buildControlNumbers, subAssemblages, assemblageLocations, assemblageItems);
  }

  public addAssemblageItem(assemblageItem: AssemblageItem): Observable<AssemblageItem>  {
    return this.assemblageApiService.addAssemblageItem(assemblageItem);
  }

  public updateAssemblageItem(assemblageItem: AssemblageItem): Observable<AssemblageItem> {
    return this.assemblageApiService.updateAssemblageItem(assemblageItem);
  }

  public deleteAssemblageItem(assemblageItem: AssemblageItem) {
      return this.assemblageApiService.deleteAssemblageItem(assemblageItem);
    }

  public getAssemblageById(id: String): Observable<Assemblage> {
    return this.assemblageApiService.getAssemblageById(id);
  }

  public updateAssemblage(assemblage: Assemblage, regenerateInstance: boolean) {
    assemblage.updatedBy = this.loginService.getCurrentUser().profile.firstName + ' ' + this.loginService.getCurrentUser().profile.lastName;
    return this.assemblageApiService.updateAssemblage(assemblage, regenerateInstance);
  }

  public setEndSupportField(assemblageItem: AssemblageItem) {
    assemblageItem.endSupportItemRelationships = '';

    if (assemblageItem.endItemRef && assemblageItem.endItemRef.length > 0) {
      assemblageItem.endSupportItemRelationships = 'End Item';
    }
    if (assemblageItem.supportItemRef && assemblageItem.supportItemRef.length > 0) {
      assemblageItem.endSupportItemRelationships = !this.utilService.isStringNullOrEmpty(assemblageItem.endSupportItemRelationships) ? assemblageItem.endSupportItemRelationships + ', Support Item'
        : 'Support Item';
    }
  }

  public allowComplete(assemblageLocation: InvItemLocation, incompleteFlagWarningMessages: string[], isEquipment: boolean, massUpdate: boolean, expirationType: string): boolean {
    let allowComplete = true;
    let size = 0;
    let assemblage = '';
    if (massUpdate) {
      assemblage = 'Assemblage - ' + assemblageLocation.assemblageInventoryRecord.assemblageRef.assemblage + ', ';
    }
    incompleteFlagWarningMessages.push('<br/>' + assemblage + 'Location - ' + assemblageLocation.locationRef.hierarchy + ':');
    size = incompleteFlagWarningMessages.length;
    if (this.utilService.isNullOrEmpty(assemblageLocation.itemStorage[0].manufacturerName)) {
      incompleteFlagWarningMessages.push('Manufacturer Name is blank.');
      allowComplete = false;
    }
    if (!isEquipment && this.utilService.isNullOrEmpty(assemblageLocation.itemStorage[0].lotNumber)) {
      incompleteFlagWarningMessages.push('Lot Number is blank.');
      allowComplete = false;
    }
    if (!isEquipment && ( this.utilService.isNullOrEmpty(assemblageLocation.itemStorage[0].stratificationRef) || this.utilService.isNullOrEmpty(assemblageLocation.itemStorage[0].stratificationRef.name)) )  {
      incompleteFlagWarningMessages.push('Stratification is blank.');
      allowComplete = false;
    }
    if (!isEquipment && this.utilService.isNullOrUndefined(assemblageLocation.itemStorage[0].expirationDate)
      && expirationType !== AssemblageItemExpirationType.NOT_DETERIORTIVE) {
      incompleteFlagWarningMessages.push('Expiration Date is required when the Expiration Type is other than ' + AssemblageItemExpirationType.NOT_DETERIORTIVE + '.');
      allowComplete = false;
    }
    if (isEquipment && this.utilService.isNullOrEmpty(assemblageLocation.itemStorage[0].serialNumber)) {
      incompleteFlagWarningMessages.push('Serial Number is blank.');
      allowComplete = false;
    }
    if (allowComplete) {
      incompleteFlagWarningMessages.splice(size - 1, 1);
    }
    return allowComplete;
  }

  public getIncompleteFlagWarningMessages(incompleteFlagWarningMessages: string[]): string {
    let warningMessge = '';
    if (!this.utilService.isArrayNullOrEmpty(incompleteFlagWarningMessages)) {
      warningMessge = 'All Assemblage Item Location updates were saved except for the Incomplete Flag.<br/>';
      warningMessge += 'The Assemblage Item Location Incomplete Flag was not cleared for the following reasons:<br/>';
      incompleteFlagWarningMessages.forEach(message => {
        warningMessge += '<br/>' + message;
      });
    }
    return warningMessge;
  }

  public buildBusinessEventsHistory(assemblage: Assemblage, inventoryRecord: InvRecord, businessEventType: string) : AssemblageBusinessEventInfo[] {
    let businessEventInfoData: AssemblageBusinessEventInfo[] = [];
    for (let i = 0; i < inventoryRecord.itemLocations.length; i++) {
      if (businessEventType === BusinessEventTypeAssemblageEnum.DESTRUCTION_LOSS) {
        let reasonCode: string = '';
        let reasonText: string = '';
        let splitted: string[] = [];
        if (!this.utilService.isNullOrEmpty(inventoryRecord.itemLocations[i].inventoryDestructionMethod.name)) {
          splitted = inventoryRecord.itemLocations[i].inventoryDestructionMethod.name.split(' - ', 2);
          reasonCode = splitted[0].trim();
          reasonText = splitted[1].trim();
        }
        let businessEventInfo = this.buildBusinessEventHistory(assemblage, inventoryRecord, businessEventType,
          inventoryRecord.itemLocations[i].inventoryAccountabilityRecord.quantity, reasonCode,reasonText,
          inventoryRecord.itemLocations[i].itemStorage[0].stratificationRef.name, businessEventType);
        businessEventInfoData.push(businessEventInfo);
      } else if(inventoryRecord.itemLocations[i].itemStorage[0].transferQuantity !== null &&
        inventoryRecord.itemLocations[i].itemStorage[0].transferQuantity > 0 ) {
        let businessEventInfo = this.buildBusinessEventHistory(assemblage, inventoryRecord, businessEventType,
          inventoryRecord.itemLocations[i].itemStorage[0].transferQuantity, '','',
          inventoryRecord.itemLocations[i].itemStorage[0].stratificationRef.name, businessEventType);
        businessEventInfoData.push(businessEventInfo);
      }
    }
    return businessEventInfoData;
  }

  public buildBusinessEventHistory(assemblage: Assemblage, inventoryRecord: InvRecord, businessEventType: string,
                                   quantity: number, reasonCode: string, reasonText: string, stratificationName: string, legacyCode: string) : AssemblageBusinessEventInfo {
    let businessEventInfo: AssemblageBusinessEventInfo = new AssemblageBusinessEventInfo();
    businessEventInfo.assemblage = assemblage;
    businessEventInfo.inventoryRecord = inventoryRecord;
    businessEventInfo.businessEventType = businessEventType;
    businessEventInfo.quantity = quantity;
    businessEventInfo.reasonCode = reasonCode;
    businessEventInfo.reasonText = reasonText;
    businessEventInfo.stratificationName = stratificationName;
    businessEventInfo.legacyCode = legacyCode;
    return businessEventInfo;
  }

  public configureMenu() {
    // remove the 'Assemblage Shipments' menu option for Non-Log Customers
    if (this.profileService.selectedProfile.isNonLogCustomer) {
      const myNav = (this.mainNavService.myNav) ? this.mainNavService.myNav : [];
      for (let i = 0; i < myNav.length; i++) {
        if (myNav[i].id === NavigationConstants.ASSEMBLAGE_NAV_ID) {
          const idx = myNav[i].navChoices.indexOf(RouteAssemblageConstants.ASSEMBLAGE_SHIPMENTS);
          myNav[i].navChoices.splice(idx, 1);
        }
      }
    }
  }
}
