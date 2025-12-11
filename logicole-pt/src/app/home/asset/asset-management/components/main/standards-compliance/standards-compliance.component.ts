import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {NotificationService} from '../../../../../../services/core';
import {AssetService} from '../../../services/asset.service';
import {UtilService} from '../../../../../../services/util.service';
import {Observable, Subject} from 'rxjs';
import {ElementConstants} from '../../../../../../constants';
import {Asset} from '../../../models/asset.model';
import {Standards} from '../../../../../work-orders/models/standards.model';
import {TextValue} from '../../../../../../models/text-value.model';
import {AssetApiService} from '../../../services/asset-api.service';
import {RegulatoryComplianceSubject} from '../../../../maintenance-procedures/models/regulatory-compliance-subject.model';
import {takeUntil} from 'rxjs/operators';
import {RegulatoryComplianceCodeRef} from '../../../../maintenance-procedures/models/regulatory-compliance-code-ref.model';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcExportSettings, LcHeaderButton} from '@lc-common-components';
import {PermissionService} from '../../../../../../services/permission.service';

@Component({
  selector: 'lc-standards-compliance',
  templateUrl: './standards-compliance.component.html',
  styleUrls: []
})
export class StandardsComplianceComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public assetCopy: Asset;
  public displayStandards: Array<Standards> = [];
  public newStandard: Standards;
  public rcCodes: Array<RegulatoryComplianceCodeRef>;
  public rcCodesOptions: TextValue[];
  public rcSubjects: Array<RegulatoryComplianceSubject> = [];
  public rcSubjectsOptions: TextValue[];
  public standardsInEdit: Map<string, Standards> = new Map<string, Standards>();
  public standardsList: Array<Standards> = [];
  public standardsListCopy: Array<Standards> = [];

  public collapsed: boolean = false;
  public loadingRcCodes: boolean = false;
  public loadingRcSubjects: boolean = false;
  public isEditing: boolean = false;

  public readonly editRpeElement: string = ElementConstants.ASSET_MANAGEMENT_EDIT_RPE;
  public readonly updateStandardsElement: string = ElementConstants.ASSET_MANAGEMENT_EDIT_RPE;
  public readonly removeStandardsElement: string = ElementConstants.ASSET_MANAGEMENT_EDIT_RPE;

  @ViewChild(LcDataWrapperComponent) public standardsDataWrapperComponent: LcDataWrapperComponent;

  public standardsExportSettings: LcExportSettings = {
    generateHeaders: true,
    fileName: 'EquipmentStandards'
  };

  private newStandardHeaderButton: LcHeaderButton = {
    actionId: 'newStandard', text: 'New', icon: 'fa-plus'
  };

  public standardsDataWrapperSettings: LcDataWrapperSettings = {
    id: 'standardsDataWrapper',
    title: 'Standards',
    headerButtons: [],
    isInnerObject: true,
    dataFields: [
      {label: 'Regulatory Compliance Code Standard', name: 'regulatoryComplianceCodeRef.name', filterable: true, sortable: true, exportable: true},
      {label: 'Regulatory Compliance Subject', name: 'regulatoryComplianceSubject', filterable: true, sortable: true, exportable: true},
      {label: 'Paragraph Number', name: 'paragraphNumber', filterable: true, sortable: true, exportable: true},
      {label: 'Paragraph Text', name: 'paragraphText', filterable: true, sortable: true, exportable: true}
    ],
    paginationSettings: {
      itemsPerPage: 10
    },
    exportSettings: this.standardsExportSettings,
    showRefresh: true
  };

  constructor(private assetApiService: AssetApiService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              public assetService: AssetService,
              public utilService: UtilService) { }

  public ngOnInit() {
    this.updateDataWrapperButtons();
    if (this.assetService.selectedAsset.standards) {
      this.standardsList = this.utilService.deepCopy(this.assetService.selectedAsset.standards);
      this.standardsListCopy = this.utilService.deepCopy(this.assetService.selectedAsset.standards);
    }

    this.loadRcCodes();
    this.loadRcSubjects();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onAddStandard(): void {
    if (this.isStandardValid(this.newStandard)) {
      this.assetService.addStandard(this.newStandard)
        .pipe(takeUntil(this.destroy$))
        .subscribe(asset => {
          this.notificationService.successMsg('Standards added successfully');
          this.newStandard = null;
          this.refreshStandards();
        });
    }
  }

  public onCancelNewStandard() {
    this.newStandard = null;
  }

  public onCancelRemove(standard: Standards): void {
    standard.isMarkedForDelete = false;
    this.isEditing = false;
  }

  public onCancelUpdate(standard: Standards): void {
    this.standardsInEdit.delete(standard.standardId);
    this.isEditing = false;
  }

  public onConfirmRemove(standard: Standards): void {
    this.isEditing = false;
    this.assetService.removeStandard(standard).pipe(
      takeUntil(this.destroy$)
    ).subscribe(workOrder => {
      this.notificationService.successMsg('Standards removed successfully');
      this.refreshStandards();
    });
  }

  public onEditStandard(standard: Standards): void {
    this.standardsInEdit.set(standard.standardId, this.utilService.deepCopy(standard));
    this.isEditing = true;
  }

  public onNewStandard(): void {
    this.newStandard = new Standards();
  }

  public onRefreshStandards(): void {
    this.refreshStandards();
  }

  public onRemoveStandard(standard: Standards): void {
    standard.isMarkedForDelete = true;
    this.isEditing = true;
  }

  public onStandardsCodeChange(standard: Standards, event: TextValue): void {
    if (event && !this.utilService.isStringNullOrEmpty(event.value)) {
      console.log('id = ' + JSON.stringify(event.value));
      standard.regulatoryComplianceCodeRef = this.utilService.deepCopy(this.rcCodes.find(codeRef => codeRef.id === event.value));
    } else {
      standard.regulatoryComplianceCodeRef = new RegulatoryComplianceCodeRef();
    }
  }

  public onStandardsDisplayUpdated(standards: Standards[]): void {
    if (standards) {
      this.displayStandards = standards;
    }
  }

  public onStandardsSubjectChange(standard: Standards, event: TextValue): void {
    if (event && !this.utilService.isStringNullOrEmpty(event.value)) {
      standard.regulatoryComplianceSubject = event.value;
    } else {
      standard.regulatoryComplianceSubject = '';
    }
  }

  public onUpdateStandard(standard: Standards): void {
    if (this.isStandardValid(standard)) {
      this.assetService.saveStandard(standard)
        .pipe(takeUntil(this.destroy$))
        .subscribe(asset => {
          this.notificationService.successMsg('Standards updated successfully');
          this.refreshStandards();
          this.standardsInEdit.delete(standard.standardId);
        });
    }
    this.isEditing = false;
  }

  private isStandardValid(standard: Standards): boolean {
    let isValid: boolean = true;
    let errMsg: string = '';

    this.formatStandard(standard);

    if (standard.regulatoryComplianceCodeRef && this.utilService.isStringNullOrEmpty(standard.regulatoryComplianceCodeRef.id)) {
      errMsg = 'Regulatory Compliance Code Standard is required';
      isValid = false;
    }
    if (this.utilService.isStringNullOrEmpty(standard.regulatoryComplianceSubject)) {
      if (isValid) {
        errMsg = 'Regulatory Compliance Subject is required';
      } else {
        errMsg += ',\nRegulatory Compliance Subject is required';
      }
      isValid = false;
    }

    if (!isValid) {
      this.notificationService.errorMsg(errMsg);
    }
    return isValid;
  }

  private formatStandard(standard: Standards) {
    if (standard.regulatoryComplianceSubject === undefined) {
      standard.regulatoryComplianceSubject = '';
    }
    if (standard.regulatoryComplianceCodeRef && standard.regulatoryComplianceCodeRef.id === undefined) {
      standard.regulatoryComplianceCodeRef = new RegulatoryComplianceCodeRef();
    }
  }

  public updateDataWrapperButtons(): void {
    this.standardsDataWrapperSettings.headerButtons = [];

    if (!this.newStandard && this.permissionService.checkElements(this.editRpeElement)) {
      this.standardsDataWrapperSettings.headerButtons.push(this.newStandardHeaderButton);
    }
  }

  private getRcCodes(): Observable<Array<RegulatoryComplianceCodeRef>> {
    return this.assetApiService.getRcCodes();
  }

  private getRcSubjects(): Observable<Array<RegulatoryComplianceSubject>> {
    return this.assetApiService.getRcSubjects();
  }

  private loadRcCodes() {
    this.loadingRcCodes = true;
    this.getRcCodes().pipe(takeUntil(this.destroy$)).subscribe(rcCodes => {
      this.loadingRcCodes = false;
      if (rcCodes && rcCodes.length > 0) {
        this.rcCodes = this.utilService.sortByName(rcCodes, 'name');
        this.rcCodesOptions = this.rcCodes.map(rcCode => {
          return {
            text: rcCode.name,
            value: rcCode.id
          };
        });
      }
    });
  }

  private loadRcSubjects() {
    this.loadingRcSubjects = true;
    this.getRcSubjects().pipe(takeUntil(this.destroy$)).subscribe(rcSubjects => {
      this.loadingRcSubjects = false;
      if (rcSubjects && rcSubjects.length > 0) {
        this.rcSubjects = this.utilService.sortByName(rcSubjects, 'name');
        this.rcSubjectsOptions = this.rcSubjects.map(rcSubject => {
          return {
            text: rcSubject.name,
            value: rcSubject.name
          };
        });
      }
    });
  }

  private refreshStandards(): void {
    this.assetService.getAssetRecordById(this.assetService.selectedAsset.id).pipe(
      takeUntil(this.destroy$)
    ).subscribe(asset => {
      this.standardsDataWrapperComponent.populateDataList(asset.standards);
    });
  }
}
