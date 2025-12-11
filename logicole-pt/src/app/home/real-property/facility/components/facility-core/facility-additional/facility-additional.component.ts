import {Component, Input, OnInit} from '@angular/core';
import {FacilityAdditional} from '../../../../models/facility-additional.model';
import {RpaSustainabilityRef} from '../../../../models/rpa-sustainability-ref.model';
import {RecordTypeRef} from '../../../../models/record-type-ref.model';
import {CommandClaimantRef} from '../../../../models/command-claimant-ref.model';
import {FacilityService} from '../../../../services/facility.service';
import {RealPropertyLookupService} from '../../../../services/real-property-lookup.service';
import {NotificationService} from '@lc-services/*';
import {FunctionalCapabilityRef} from '../../../../models/functional-capability-ref.model';
import {UtilService} from '../../../../../../services/util.service';
import {PermissionService} from '../../../../../../services/permission.service';
import {ElementConstants} from '@lc-constants/*';

@Component({
  selector: 'lc-facility-additional',
  templateUrl: './facility-additional.component.html',
  styles: []
})
export class FacilityAdditionalComponent implements OnInit {

  @Input() public newFacility: boolean = false;

  public collapsed: boolean = false;
  public editingAdditionalInformation: boolean = false;

  public facilityAdditionalEdit: FacilityAdditional;

  public rpaSustainabilityRefs: RpaSustainabilityRef[] = [];
  public recordTypeRefs: RecordTypeRef[] = [];
  public commandClaimantRefs: CommandClaimantRef[] = [];
  public functionalCapabilityRefs: FunctionalCapabilityRef[] = [];
  public loadingRpaSustainabilityRefs: boolean = false;
  public loadingRecordTypeRefs: boolean = false;
  public loadingCommandClaimantRefs: boolean = false;

  public loadingFunctionalCapabilityRefs: boolean = false;
  public canEdit: boolean = false;

  constructor(public facilityService: FacilityService,
              public utilService: UtilService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private realPropertyLookupService: RealPropertyLookupService) {
  }

  public ngOnInit() {
    this.canEdit = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_FACILITY_ADDITIONAL_INFO_EDIT);
    this.loadRpaSustainabilityRefs();
    this.loadRecordTypeRefs();
    this.loadCommandClaimantRefs();
    this.loadFunctionalCapabilityRefs();
    if (this.newFacility) {
      this.facilityAdditionalEdit = new FacilityAdditional();
      this.collapsed = true;
    }
  }

  private loadRpaSustainabilityRefs(): void {
    this.loadingRpaSustainabilityRefs = true;
    this.realPropertyLookupService.getRpaSustainabilityRefs().subscribe(refs => {
      this.rpaSustainabilityRefs = this.utilService.sortByName(refs, 'code')
        .map(ref => this.mapRpaSustainabilityDisplayText(ref));
      this.loadingRpaSustainabilityRefs = false;
    });
  }

  private loadRecordTypeRefs(): void {
    this.loadingRecordTypeRefs = true;
    this.realPropertyLookupService.getRecordTypeRefs().subscribe(refs => {
      this.recordTypeRefs = this.utilService.sortByName(refs, 'code')
        .map(ref => this.mapRecordTypeDisplayText(ref));
      this.loadingRecordTypeRefs = false;
    });
  }

  private loadCommandClaimantRefs(): void {
    this.loadingCommandClaimantRefs = true;
    this.realPropertyLookupService.getCommandClaimantRefs().subscribe(refs => {
      this.commandClaimantRefs = this.utilService.sortByName(refs, 'code')
        .map(ref => this.mapCommandClaimantDisplayText(ref));
      this.loadingCommandClaimantRefs = false;
    });
  }

  private loadFunctionalCapabilityRefs(): void {
    this.loadingFunctionalCapabilityRefs = true;
    this.realPropertyLookupService.getFunctionalCapabilityRefs().subscribe(refs => {
      this.functionalCapabilityRefs = this.utilService.sortByName(refs, 'code')
        .map(ref => this.mapFunctionalCapabilityDisplayText(ref));
      this.loadingFunctionalCapabilityRefs = false;
    });
  }

  public editFacilityAdditionalInfo(): void {
    // DSE-4698 when edit is clicked always make sure section is shown
    this.collapsed = false;

    this.facilityAdditionalEdit = new FacilityAdditional(this.facilityService.selectedFacility);
    this.setDropdownDisplayTextForSelections();
    this.setEditing(true);
  }

  public cancelEditFacilityAdditional(): void {
    this.setEditing(false);
  }

  public saveFacilityAdditional(): void {
    if (this.isValid()) {
      this.facilityService.updateFacilityAdditional(this.facilityAdditionalEdit).subscribe(facilityAdditional => {
        this.setFacilityAdditional(facilityAdditional);
        this.notificationService.successMsg('Additional Information has been updated');
        this.setEditing(false);

        // refresh Facility Summaries list - since Command Claimant Code could be changed
        this.facilityService.refreshFacilityManagementDataRequired$.next(true);
      });
    }
  }

  private setFacilityAdditional(facilityAdditional: FacilityAdditional): void {
    this.facilityService.selectedFacility.rpaSustainabilityRef = facilityAdditional.rpaSustainabilityRef;
    this.facilityService.selectedFacility.propertyRecord = facilityAdditional.propertyRecord;
    this.facilityService.selectedFacility.recordTypeRef = facilityAdditional.recordTypeRef;
    this.facilityService.selectedFacility.rpaCommandClaimantRef = facilityAdditional.rpaCommandClaimantRef;
    this.facilityService.selectedFacility.rpaUtilizationRate = facilityAdditional.rpaUtilizationRate;
    this.facilityService.selectedFacility.rpaCurrentUseFunctionRef = facilityAdditional.rpaCurrentUseFunctionRef;
    this.facilityService.selectedFacility.isIncludedInMajorRangeTest = facilityAdditional.isIncludedInMajorRangeTest;
    this.facilityService.selectedFacility.rpaNeigborhoodName = facilityAdditional.rpaNeigborhoodName;
    this.facilityService.selectedFacility.rpaDescription = facilityAdditional.rpaDescription;
  }

  public isValid(): boolean {
    // TODO
    return true;
  }

  public sustainabilityCodeChanged(): void {
    if (this.utilService.isNullOrEmpty(this.facilityAdditionalEdit.rpaSustainabilityRef)) {
      this.facilityAdditionalEdit.rpaSustainabilityRef = new RpaSustainabilityRef();
    }
  }

  public recordTypeChanged(): void {
    if (this.utilService.isNullOrEmpty(this.facilityAdditionalEdit.recordTypeRef)) {
      this.facilityAdditionalEdit.recordTypeRef = new RecordTypeRef();
    }
  }

  public commandClaimantChanged(): void {
    if (this.utilService.isNullOrEmpty(this.facilityAdditionalEdit.rpaCommandClaimantRef)) {
      this.facilityAdditionalEdit.rpaCommandClaimantRef = new CommandClaimantRef();
    }
  }

  public functionalCapabilityChanged(): void {
    if (this.utilService.isNullOrEmpty(this.facilityAdditionalEdit.rpaCurrentUseFunctionRef)) {
      this.facilityAdditionalEdit.rpaCurrentUseFunctionRef = new FunctionalCapabilityRef();
    }
  }

  public compareRefById(ref1: any, ref2: any) {
    return ref1 && ref2 ? ref1.id === ref2.id : ref1 === ref2;
  }

  public isDifferencesWithRpim(facilityToCompare) {
    let isDifference = false;
    if (this.facilityService.rpimAsset) {
      if (this.isDifferenceWithRpimCommandClaimantCode(facilityToCompare.rpaCommandClaimantRef.code)) {
        isDifference = true;
      }
      if (this.isDifferenceWithRpimFunctionalCapabilityCode(facilityToCompare.rpaCurrentUseFunctionRef.code)) {
        isDifference = true;
      }
      if (this.isDifferenceWithRpimUtilizationRate(facilityToCompare.rpaUtilizationRate)) {
        isDifference = true;
      }
      if (this.isDifferenceWithRpimNeighborhoodName(facilityToCompare.rpaNeigborhoodName)) {
        isDifference = true;
      }
      if (this.isDifferenceWithRpimDescriptionText(facilityToCompare.rpaDescription)) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimCommandClaimantCode(code) {
    let isDifference = false;
    if (this.facilityService.rpimAsset) {
      isDifference = this.facilityService.isDifferenceWithRpimValueString(this.facilityService.rpimAsset.rpaCommandClaimantCode, code);
    }
    return isDifference;
  }

  public isDifferenceWithRpimFunctionalCapabilityCode(code) {
    let isDifference = false;
    if (this.facilityService.rpimAsset) {
      isDifference = this.facilityService.isDifferenceWithRpimValueString(this.facilityService.rpimAsset.rpaCurrentUseFunctionalCapabilityCode, code);
    }
    return isDifference;
  }

  public isDifferenceWithRpimUtilizationRate(rate) {
    let isDifference = false;
    if (this.facilityService.rpimAsset && this.facilityService.rpimAsset.rpaUtilizationRate) {
      if (this.facilityService.doesRpirDataContainError(this.facilityService.rpimAsset.rpaUtilizationRate)) {
        isDifference = true;
      } else if (this.facilityService.rpimAsset.rpaUtilizationRate.indexOf('%') === this.facilityService.rpimAsset.rpaUtilizationRate.length - 1) {
        const rpimRate: number = parseFloat(this.facilityService.rpimAsset.rpaUtilizationRate);
        if (!isNaN(rpimRate) && rpimRate !== rate) {
          isDifference = true;
        }
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimNeighborhoodName(name) {
    let isDifference = false;
    if (this.facilityService.rpimAsset) {
      isDifference = this.facilityService.isDifferenceWithRpimValueString(this.facilityService.rpimAsset.rpaNeighborhoodName, name);
    }
    return isDifference;
  }

  public isDifferenceWithRpimDescriptionText(text) {
    let isDifference = false;
    if (this.facilityService.rpimAsset) {
      isDifference = this.facilityService.isDifferenceWithRpimValueString(this.facilityService.rpimAsset.rpaDescriptionText, text);
    }
    return isDifference;
  }

  public setCommandClaimantByCode(code) {
    if (code !== undefined && code !== null) {
      for (let i: number = 0; i < this.commandClaimantRefs.length; i++) {
        if (this.commandClaimantRefs[i].code === code) {
          this.facilityAdditionalEdit.rpaCommandClaimantRef = this.commandClaimantRefs[i];
          break;
        }
      }
    }
  }

  public setFunctionalCapabilityByCode(code) {
    if (code !== undefined && code !== null) {
      for (let i: number = 0; i < this.functionalCapabilityRefs.length; i++) {
        if (this.functionalCapabilityRefs[i].code === code) {
          this.facilityAdditionalEdit.rpaCurrentUseFunctionRef = this.functionalCapabilityRefs[i];
          break;
        }
      }
    }
  }

  public getUtilizationRateFromRPIR(): number {
    if (this.facilityService.rpimAsset && this.facilityService.rpimAsset.rpaUtilizationRate) {
      if (this.facilityService.doesRpirDataContainError(this.facilityService.rpimAsset.rpaUtilizationRate)) {
        return 0;
      } else if (this.facilityService.rpimAsset.rpaUtilizationRate.indexOf('%') === this.facilityService.rpimAsset.rpaUtilizationRate.length - 1) {
        const rpimRate: number = parseFloat(this.facilityService.rpimAsset.rpaUtilizationRate);
        if (!isNaN(rpimRate)) {
          return rpimRate;
        } else {
          return 0;
        }
      } else {
        const rpimRate: number = parseFloat(this.facilityService.rpimAsset.rpaUtilizationRate);
        if (!isNaN(rpimRate)) {
          return rpimRate;
        } else {
          return 0;
        }
      }
    }
  }

  private setEditing(isEditing: boolean): void {
    this.editingAdditionalInformation = isEditing;
    this.facilityService.editingAnyFacilitySection = isEditing;
  }

  private mapRpaSustainabilityDisplayText(ref: RpaSustainabilityRef) {
    return {
      ...ref,
      displayText: `${ref.code} - ${ref.title}`
    };
  }

  private mapRecordTypeDisplayText(ref: RecordTypeRef) {
    return {
      ...ref,
      displayText: `${ref.code} - ${ref.name}`
    };
  }

  private mapCommandClaimantDisplayText(ref: CommandClaimantRef) {
    return {
      ...ref,
      displayText: `${ref.code} - ${ref.description}`
    };
  }

  private mapFunctionalCapabilityDisplayText(ref: FunctionalCapabilityRef) {
    return {
      ...ref,
      displayText: `${ref.code} - ${ref.definition}`
    };
  }

  private setDropdownDisplayTextForSelections(): void {
    this.facilityAdditionalEdit.rpaSustainabilityRef = this.mapRpaSustainabilityDisplayText(this.facilityAdditionalEdit.rpaSustainabilityRef);
    this.facilityAdditionalEdit.recordTypeRef = this.mapRecordTypeDisplayText(this.facilityAdditionalEdit.recordTypeRef);
    this.facilityAdditionalEdit.rpaCommandClaimantRef = this.mapCommandClaimantDisplayText(this.facilityAdditionalEdit.rpaCommandClaimantRef);
    this.facilityAdditionalEdit.rpaCurrentUseFunctionRef = this.mapFunctionalCapabilityDisplayText(this.facilityAdditionalEdit.rpaCurrentUseFunctionRef);
  }
}
