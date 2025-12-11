import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {MaintenanceProcedure} from '../../models/maintenance-procedure.model';
import {MaintenanceProcedureService} from '../../services/maintenance-procedure.service';
import {MaintenanceProceduresApiService} from '../../services/maintenance-procedures-api.service';
import {LoggerService, NotificationService} from '../../../../../services/core';
import {FrequencyRef} from '../../models/frequency-ref.model';
import {SkillRef} from '../../models/skill-ref.model';
import {NgForm} from '@angular/forms';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {ProcedureType} from '../../models/procedure-type.model';
import {UtilService} from '../../../../../services/util.service';
import {RegulatoryComplianceAction} from '../../models/regulatory-compliance-action.model';
import {RegulatoryComplianceCode} from '../../models/regulatory-compliance-code.model';
import {ItemRecipient} from '../../models/item-recipient.model';
import {RegulatoryComplianceSubject} from '../../models/regulatory-compliance-subject.model';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../services/permission.service';
import {LcMessageBoxComponent} from '@lc-common-components';
import {MessageBoxConfiguration} from '@lc-app-models';
import {NomenclatureRef} from '../../../classification/nomenclature/models/nomenclature-ref.model';
import {NomenclatureForDropdown} from '../../../classification/nomenclature/models/nomenclature-for-dropdown.model';

@Component({
  selector: 'lc-maintenance-procedure-detail-header',
  templateUrl: './procedure-detail-header.component.html'
})
export class ProcedureDetailHeaderComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public editMode: boolean = false;

  public frequencyRefs: FrequencyRef[] = [];
  public frequencyRefOptions: any[];
  public procedureTypes: ProcedureType[];
  public procedureTypeOptions: any[];
  public regulatoryComplianceActions: RegulatoryComplianceAction[];
  public regulatoryComplianceActionOptions: any[];
  public regulatoryComplianceCodes: RegulatoryComplianceCode[];
  public regulatoryComplianceCodeOptions: any[];
  public skillRefs: SkillRef[] = [];
  public skillsRefOptions: any[];
  public eProcedureOccupancyTypeOptions: string[] = [];
  public itemRecipients: ItemRecipient[];
  public itemRecipientOptions: any[];
  public regulatoryComplianceSubjects: RegulatoryComplianceSubject[];
  public regulatoryComplianceSubjectOptions: any[];
  public editElement: string = ElementConstants.ASSET_MAINTENANCE_PROCEDURES_EDIT;
  public statusUpdateElement: string = ElementConstants.ASSET_MAINTENANCE_PROCEDURES_STATUS_UPDATE;
  public updateRpssElement: string = ElementConstants.ASSET_MAINTENANCE_RPSS_PROC_UPDATE;
  public canEdit: boolean = false;
  public canEditStatus: boolean = false;
  public newStatus: boolean = false;
  public isProcAuthoritative: boolean = false;
  public hasSchedules: boolean = false;
  public nomenclatureOptions: NomenclatureForDropdown[] = [];
  public loadingNomenclatureOptions: boolean = false;

  public get yesNo(): object[] {
    return [{value: true, text: 'Yes'}, {value: false, text: 'No'}];
  }

  @ViewChild('procedureDetailForm')
  public procedureDetailForm: NgForm;

  @ViewChild('confirmMaintenanceProcedureStatusBox', {static: true}) public confirmMaintenanceProcedureStatusBox: LcMessageBoxComponent;
  public confirmMaintenanceProcedureStatusBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false,
    showLargeModal: false,
    allowEscapeToClose: false,
    allowBackdropClickToClose: false
  };

  constructor(public maintenanceProcedureService: MaintenanceProcedureService,
              public maintenanceProcedureApiService: MaintenanceProceduresApiService,
              public utilService: UtilService,
              private logger: LoggerService,
              public notificationService: NotificationService,
              private permissionService: PermissionService) {
  }

  public ngOnInit(): void {
    this.subscribeToRefreshComponents();
    this.load();
  }

  private load(): void {
    this.canEdit = false;
    this.canEditStatus = false;
    this.isProcAuthoritative = this.maintenanceProcedureService.isCurrentProcedureAuthoritative();
    if (this.isProcAuthoritative) {
      if (this.permissionService.checkElements(this.updateRpssElement)) {
        this.canEdit = true;
        this.canEditStatus = true;
      }
    } else {
      if (this.permissionService.checkElements(this.editElement)) {
        this.canEdit = true;
      }
      if (this.permissionService.checkElements(this.statusUpdateElement)) {
        this.canEditStatus = true;
      }
    }

    this.newStatus = this.maintenanceProcedureService.currentMaintenanceProcedure.isActive;

    this.subscribeToScheduleCheckRefresh();
    this.refreshFrequency();
    this.refreshProcedureType();
    this.refreshRegulatoryComplianceAction();
    this.refreshRegulatoryComplianceCode();
    this.refreshSkills();
    this.refreshEProcedureOccupancyTypes();
    this.loadNomenclatureDropdown();
    this.refreshItemRecipient();
    this.refreshRegulatoryComplianceSubject();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private subscribeToRefreshComponents(): void {
    this.logger.info('subscribeTOReloadComponents()');
    this.utilService.subscribeToRefresh(this.destroy$,
      this.maintenanceProcedureService.refreshComponents$,
      this.load.bind(this));
  }

  private subscribeToScheduleCheckRefresh(): void {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.maintenanceProcedureService.refreshScheduleCheck$,
      this.refreshScheduleCheck.bind(this));
  }

  private refreshScheduleCheck(): void {
    this.hasSchedules = this.procedureHasSchedules();
  }

  private procedureHasSchedules(): boolean {
    let retVal: boolean = false;
    const procedure = this.maintenanceProcedureService.currentMaintenanceProcedure;
    if (typeof procedure.scheduleCheck !== 'undefined') {
      retVal = procedure.scheduleCheck.includedInAnySchedules;
    }
    return retVal;
  }

  public handleProcedureTypeChange(selectedProcedureType: any): void {
    if (!this.utilService.isNullOrUndefined(selectedProcedureType) && selectedProcedureType === 'Regulatory Compliance')  {
      this.setNomenclature(null);
    }else{
      this.maintenanceProcedureService.nomenclatureSearchInput=null
      this.maintenanceProcedureService.editProcedure.nomenclatureRef=null;
    }
  }

  public setNomenclature(selectedNomenclature: any): void {
    if (this.utilService.isStringNullOrEmpty(selectedNomenclature)) {
      this.clearNomenclatureRelatedFields();
      return;
    }
    const nomenclatureRef = new NomenclatureRef(selectedNomenclature);
    this.maintenanceProcedureApiService.getNomenclatureById(nomenclatureRef.id).subscribe(nomenclature => {
      this.maintenanceProcedureService.editProcedure.nomenclatureRef = nomenclatureRef;
      this.maintenanceProcedureService.editProcedure.facilitySystemRef = nomenclature.facilitySystemRef;
      this.maintenanceProcedureService.editProcedure.facilitySubsystemRef = nomenclature.facilitySubsystemRef;
      this.maintenanceProcedureService.editProcedure.assemblyCategoryRef = nomenclature.assemblyCategoryRef;
    });
  }

  private clearNomenclatureRelatedFields(): void {
    this.maintenanceProcedureService.editProcedure.nomenclatureRef = null;
    this.maintenanceProcedureService.editProcedure.facilitySystemRef = null;
    this.maintenanceProcedureService.editProcedure.facilitySubsystemRef = null;
    this.maintenanceProcedureService.editProcedure.assemblyCategoryRef = null;
  }

  private loadNomenclatureDropdown() {
    this.loadingNomenclatureOptions = true;
    this.maintenanceProcedureApiService.getNomenclaturesForDropdown()
      .pipe(takeUntil(this.destroy$))
      .subscribe(data => {
        this.nomenclatureOptions = data.map(nomenclatureOption => {
          return {
            ...nomenclatureOption,
            optionValue: this.formatNomenclatureOption(nomenclatureOption)
          };
        });
        this.loadingNomenclatureOptions = false;
      });
  }

  private formatNomenclatureOption(nfd: NomenclatureForDropdown): string {
    const dash = ' - ';
    const slashes = ' // ';
    const nomenString = nfd.nomenclatureCode + dash + nfd.nomenclatureText;
    const facSystemString = nfd.facilitySystemCode + dash + nfd.facilitySystemDescription;
    const facSubsystemString = nfd.facilitySubsystemCode + dash + nfd.facilitySubsystemDescription;
    const assemblyCatString = nfd.assemblyCategoryCode + dash + nfd.assemblyCategoryDescription;

    return (nomenString + slashes + facSystemString + slashes + facSubsystemString + slashes + assemblyCatString);
  }

  public refreshFrequency() {
    this.maintenanceProcedureApiService.getAllFrequencyRefs().pipe(
      takeUntil(this.destroy$)
    ).subscribe(result => {
        this.frequencyRefs = result;
        if (this.frequencyRefs && this.frequencyRefs.length > 0) {
          this.frequencyRefOptions = this.frequencyRefs.map(frequencyRef => {
            return {
              text: frequencyRef.name,
              value: frequencyRef.id
            };
          });
        }
      }
    );
  }

  public refreshProcedureType() {
    this.maintenanceProcedureApiService.getProcedureTypes().pipe(
      takeUntil(this.destroy$)
    ).subscribe(result => {
        if (result) {
          this.procedureTypes = this.utilService.sortByName(result, 'description');
          this.procedureTypeOptions = this.procedureTypes.map(procedureType => {
            return {
              text: procedureType.description,
              value: procedureType.description
            };
          });
        }
      }
    );
  }

  public refreshRegulatoryComplianceAction() {
    this.maintenanceProcedureApiService.getRegulatoryComplianceActions().pipe(takeUntil(this.destroy$)).subscribe(result => {
      if (result) {
        this.regulatoryComplianceActions = this.utilService.sortByName(result, 'name');
        this.regulatoryComplianceActionOptions = this.regulatoryComplianceActions.map(action => {
          return {
            text: action.name,
            value: action.id
          };
        });
      }
    });
  }

  public refreshRegulatoryComplianceCode() {
    this.maintenanceProcedureApiService.getRegulatoryComplianceCodes().pipe(takeUntil(this.destroy$)).subscribe(result => {
      if (result) {
        this.regulatoryComplianceCodes = this.utilService.sortByName(result, 'name');
        this.regulatoryComplianceCodeOptions = this.regulatoryComplianceCodes.map(code => {
          return {
            text: code.name,
            value: code.id
          };
        });
      }
    });
  }

  public refreshItemRecipient() {
    this.maintenanceProcedureApiService.getAllItemRecipients()
      .pipe(takeUntil(this.destroy$))
      .subscribe(result => {
        if (result) {
          this.itemRecipients = this.utilService.sortByName(result, 'name');
          this.itemRecipientOptions = this.itemRecipients.map(itemRecipient => {
            return {
              text: itemRecipient.name,
              value: itemRecipient.name
            };
          });
        }
      });
  }

  public refreshRegulatoryComplianceSubject() {
    this.maintenanceProcedureApiService.getRegulatoryComplianceSubjects()
      .pipe(takeUntil(this.destroy$))
      .subscribe(result => {
        if (result) {
          this.regulatoryComplianceSubjects = this.utilService.sortByName(result, 'name');
          this.regulatoryComplianceSubjectOptions = this.regulatoryComplianceSubjects.map(rcSubject => {
            return {
              text: rcSubject.name,
              value: rcSubject.name
            };
          });
        }
      });
  }

  public refreshSkills() {
    this.maintenanceProcedureApiService.getAllSkills().pipe(
      takeUntil(this.destroy$)
    ).subscribe(result => {
        this.skillRefs = result;
        if (this.skillRefs && this.skillRefs.length > 0) {
          this.skillsRefOptions = this.skillRefs.map(skill => {
            return {
              text: skill.name,
              value: skill.id
            };
          });
        }
      }
    );
  }

  public refreshEProcedureOccupancyTypes() {
    this.maintenanceProcedureApiService.getEProcedureOccupancyTypes().pipe(
      takeUntil(this.destroy$)
    ).subscribe(result => {
        this.eProcedureOccupancyTypeOptions = result;
      }
    );
  }

  public onFrequencyChange(event): void {
    const id: string = event;
    const pos: number = this.frequencyRefs.findIndex(ref => ref.id === id);
    this.maintenanceProcedureService.editProcedure.frequencyRef = this.frequencyRefs[pos];
  }

  public onSkillChange(event): void {
    const id: string = event;
    const pos: number = this.skillRefs.findIndex(ref => ref.id === id);
    this.maintenanceProcedureService.editProcedure.skillRef = this.skillRefs[pos];
  }

  public compareRefById(ref1: any, ref2: any) {
    return ref1 && ref2 ? ref1.id === ref2.id : ref1 === ref2;
  }

  public startEditMaintenanceProcedure() {
    this.maintenanceProcedureService.updateEditProcedure();
    this.editMode = true;
    this.maintenanceProcedureService.isSectionBeingEdited = this.editMode;
  }

  public saveProcedureHeader(): void {
    if (this.procedureDetailForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.procedureDetailForm));
    } else if (this.occupancyTypesAreValid()) {
      this.maintenanceProcedureService.saveProcedureHeader().pipe(
        takeUntil(this.destroy$)
      ).subscribe(() => {
        this.editMode = false;
        this.maintenanceProcedureService.isSectionBeingEdited = this.editMode;
        this.notificationService.successMsg('Maintenance Procedure details saved successfully');
      });
    }
  }

  public occupancyTypesAreValid(): boolean {
    let retVal: boolean = true;
    if (this.maintenanceProcedureService.selectedEProcedureOccupancyTypes) {
      const selectedOccTypes = this.maintenanceProcedureService.selectedEProcedureOccupancyTypes;
      if (selectedOccTypes.includes('None') && selectedOccTypes.length > 1) {
        this.notificationService.errorMsg(
          'Cannot select more than one occupancy type if one of them is "None"');
        retVal = false;
      }
    }
    return retVal;
  }

  public cancelEditMaintenanceProcedureDetail() {
    this.maintenanceProcedureService.editProcedure = new MaintenanceProcedure(this.maintenanceProcedureService.currentMaintenanceProcedure);
    this.editMode = false;
    this.maintenanceProcedureService.isSectionBeingEdited = this.editMode;
  }

  public clonedProcedureExists() {
    return this.maintenanceProcedureService.clonedProcedure != null;
  }

  public setAgencyName() {
    this.maintenanceProcedureService.editProcedure.agencyName = this.maintenanceProcedureService.clonedProcedure.agencyName;
  }

  public setMaintDriver() {
    this.maintenanceProcedureService.editProcedure.maintDriver = this.maintenanceProcedureService.clonedProcedure.maintDriver;
  }

  public setMaintDriverAgency() {
    this.maintenanceProcedureService.editProcedure.maintDriverAgency = this.maintenanceProcedureService.clonedProcedure.maintDriverAgency;
  }

  public setMaintDriverPara() {
    this.maintenanceProcedureService.editProcedure.maintDriverPara = this.maintenanceProcedureService.clonedProcedure.maintDriverPara;
  }

  public setAccreditationParagraph() {
    this.maintenanceProcedureService.editProcedure.accreditationParagraph = this.maintenanceProcedureService.clonedProcedure.accreditationParagraph;
  }

  public setAccreditationReference() {
    this.maintenanceProcedureService.editProcedure.accreditationReference = this.maintenanceProcedureService.clonedProcedure.accreditationReference;
  }

  public isDetailHeaderValid(): boolean {
    Object.keys(this.procedureDetailForm.controls).forEach((control: string) => {
      this.procedureDetailForm.form.get(control).updateValueAndValidity();
    });

    if (!this.procedureDetailForm.valid) {
      this.notificationService.errorMsg('Complete all required fields');
      return false;
    }
    return true;
  }

  public regulatoryComplianceActionValueChanged(id: string): void {
    this.maintenanceProcedureService.editProcedure
      .regulatoryComplianceActionRef = this.regulatoryComplianceActions.find(actionRef => actionRef.id === id);
  }

  public regulatoryComplianceCodeValueChanged(id: string): void {
    this.maintenanceProcedureService.editProcedure
      .regulatoryComplianceCodeRef = this.regulatoryComplianceCodes.find(actionRef => actionRef.id === id);
  }

  public verifyProcedureIdentifier(procedureIdentifier: string) {
    if (this.procedureIdentifierHasChanged()) {
      this.checkIfProcedureIdentifierExists(procedureIdentifier);
    } else {
      this.displayProcedureIdentifierMessage(false);
    }
  }

  private checkIfProcedureIdentifierExists(procedureIdentifier: string): void {
    this.maintenanceProcedureApiService.procedureIdentifierExists(procedureIdentifier)
      .pipe(takeUntil(this.destroy$))
      .subscribe(error => this.displayProcedureIdentifierMessage(error));
  }

  private displayProcedureIdentifierMessage(error: boolean): void {
    if (error) {
      this.notificationService.errorMsg('The Procedure Identifier already exists');
    } else {
      this.notificationService.successMsg('Procedure Identifier is ok');
    }
  }

  private procedureIdentifierHasChanged(): boolean {
    return this.maintenanceProcedureService.currentMaintenanceProcedure.procedureIdentifier !== this.maintenanceProcedureService.editProcedure.procedureIdentifier;
  }

  public showConfirmMaintenanceProcedureActiveBox(): void {
    if (this.canEditStatus) {
      this.confirmMaintenanceProcedureStatusBox.showDialog();
    }
  }

  public confirmMaintenanceProcedureStatus(action: string) {
    if (this.canEditStatus && action === 'Yes') {
      this.maintenanceProcedureService.setProcedureActive(this.newStatus)
        .pipe(takeUntil(this.destroy$))
        .subscribe(() => {
          this.maintenanceProcedureService.currentMaintenanceProcedure.isActive = this.newStatus;
          this.notificationService.successMsg(`Record status has been set to ${this.utilService.getActiveFormatted(this.maintenanceProcedureService.currentMaintenanceProcedure.isActive)}`);
        }, () => {
          this.newStatus = this.maintenanceProcedureService.currentMaintenanceProcedure.isActive;
        });
    }
    if (this.canEditStatus && action === 'No') {
      this.newStatus = this.maintenanceProcedureService.currentMaintenanceProcedure.isActive;
    }
  }

  public itemRecipientValueChanged(name: string): void {
    this.maintenanceProcedureService.editProcedure.itemRecipient = name;
  }

  public regulatoryComplianceSubjectValueChanged(name: string): void {
    this.maintenanceProcedureService.editProcedure.regulatoryComplianceSubject = name;
  }

}
