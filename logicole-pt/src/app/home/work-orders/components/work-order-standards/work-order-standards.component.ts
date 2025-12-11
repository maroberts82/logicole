import {
  Component,
  EventEmitter,
  Input,
  OnChanges,
  OnDestroy,
  OnInit,
  Output,
  SimpleChanges,
  ViewChild
} from '@angular/core';
import {Subject} from 'rxjs';
import {ElementConstants} from '@lc-constants/*';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcExportSettings, LcHeaderButton} from '@lc-common-components';
import {WorkOrdersService} from '../../services/work-orders.service';
import {NotificationService} from '@lc-services/*';
import {PermissionService} from '../../../../services/permission.service';
import {UtilService} from '../../../../services/util.service';
import {takeUntil} from 'rxjs/operators';
import {Standards} from '../../models/standards.model';
import {RegulatoryComplianceSubject} from '../../../asset/maintenance-procedures/models/regulatory-compliance-subject.model';
import {RegulatoryComplianceCodeRef} from '../../../asset/maintenance-procedures/models/regulatory-compliance-code-ref.model';
import {TextValue} from '../../../../models/text-value.model';
import {WorkOrder} from '../../models/work-order.model';

@Component({
  selector: 'lc-work-order-standards',
  templateUrl: './work-order-standards.component.html'
})
export class WorkOrderStandardsComponent implements OnInit, OnChanges, OnDestroy {
  @Input()
  public workOrder: WorkOrder;
  @Input()
  public isEditDisabled: boolean = false;
  @Output()
  public editTriggered: EventEmitter<boolean> = new EventEmitter<boolean>();
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public newStandard: Standards;
  public standardsInEdit: Map<string, Standards> = new Map<string, Standards>();
  public displayStandards: Array<Standards> = [];
  public regulatoryComplianceCodeRef: RegulatoryComplianceCodeRef[];
  public regulatoryComplianceCodeOptions: TextValue[];
  public regulatoryComplianceSubjects: RegulatoryComplianceSubject[];
  public regulatoryComplianceSubjectOptions: TextValue[];

  public isAllowedToAddStandardElement: boolean;
  public isAllowedToUpdateStandardsElement: boolean;
  public isAllowedToRemoveStandardsDetailsElement: boolean;
  public showDeleteActions: boolean = false;

  @ViewChild(LcDataWrapperComponent)
  public standardsDataWrapperComponent: LcDataWrapperComponent;

  public standardsExportSettings: LcExportSettings = {
    generateHeaders: true,
    fileName: 'workOrderStandards'
  };

  private newStandardHeaderButton: LcHeaderButton = {
    actionId: 'newStandard', text: 'New', icon: 'fa-plus', isDisabled: this.isEditDisabled,
    tooltipSettings: {
      text: 'Add New Standard',
      placement: 'top',
      ariaLabel: 'Add New Standard'
    }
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

  public isStandardEntryRequired: boolean;
  private readonly REQUIRED_CLASSIFICATION_TYPES: string[] = ['Regulatory Compliance Management'];

  constructor(public workOrdersService: WorkOrdersService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private utilService: UtilService) {
  }

  public ngOnInit() {
    this.loadData();

    this.populateRegulatoryComplianceCodeList();
    this.populateRegulatoryComplianceSubjectList();
    this.determineCodeAndSubjectRequired();
    this.updatePermissions();

    this.utilService.subscribeToRefresh(this.destroy$,
      this.workOrdersService.updatePermissions$,
      this.updatePermissions.bind(this));
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes) {
      if (changes.workOrder && !changes.workOrder.isFirstChange()) {
        this.loadData();
        this.determineCodeAndSubjectRequired();
      }
      if (changes.isEditDisabled && !changes.isEditDisabled.isFirstChange()) {
        this.newStandardHeaderButton.isDisabled = changes.isEditDisabled.currentValue;
      }
    }

    if (changes && changes.isEditDisabled) {
      this.updatePermissions();
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private loadData() {
    this.displayStandards = [];
    this.workOrdersService.getStandardsForWorkOrder(this.workOrder.id).pipe(takeUntil(this.destroy$)).subscribe((standards) => {
      if (standards) {
        this.displayStandards = this.mapFieldsForExport(standards);
        if (this.standardsDataWrapperComponent && this.standardsDataWrapperComponent.populateDataList) {
          this.standardsDataWrapperComponent.populateDataList(this.displayStandards);
        }
      }
    });
  }

  private mapFieldsForExport(standards: Standards[]) {
    return standards.map(standard => {
      return {
        ...standard,
        ['regulatoryComplianceCodeRef.name']: this.utilService.isNullOrEmpty(standard.regulatoryComplianceCodeRef.name) ? '' : standard.regulatoryComplianceCodeRef.name,
        regulatoryComplianceSubject: this.utilService.isNullOrEmpty(standard.regulatoryComplianceSubject) ? '' : standard.regulatoryComplianceSubject,
        paragraphNumber: this.utilService.isNullOrEmpty(standard.paragraphNumber) ? '' : standard.paragraphNumber,
        paragraphText: this.utilService.isNullOrEmpty(standard.paragraphText) ? '' : standard.paragraphText
      };
    });
  }

  private populateRegulatoryComplianceCodeList() {
    this.workOrdersService.getRegulatoryComplianceCodeRefs().pipe(takeUntil(this.destroy$)).subscribe(result => {
      if (result) {
        this.regulatoryComplianceCodeRef = this.utilService.sortByName(result, 'name');
        this.regulatoryComplianceCodeOptions = this.regulatoryComplianceCodeRef.map(action => {
          return {
            text: action.name,
            value: action.id
          };
        });
      }
    });
  }

  private populateRegulatoryComplianceSubjectList() {
    this.workOrdersService.getRegulatoryComplianceSubjects().pipe(takeUntil(this.destroy$)).subscribe(result => {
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

  public updateDataWrapperButtons(): void {
    this.standardsDataWrapperSettings.headerButtons = [];

    if (this.isAllowedToAddStandardElement) {
      this.newStandardHeaderButton.isDisabled = this.isEditDisabled || !this.utilService.isNullOrEmpty(this.newStandard);
      this.standardsDataWrapperSettings.headerButtons.push(this.newStandardHeaderButton);
    }
  }

  public onStandardsDisplayUpdated(standards: Standards[]): void {
    if (standards) {
      this.displayStandards = standards.length ? standards : [];
    }
  }

  public onNewStandard(): void {
    this.newStandard = new Standards();
    this.newStandard.paragraphText = '';
    this.newStandard.paragraphNumber = '';
    this.editTriggered.emit(true);
  }

  public onRefreshStandards(): void {
    this.loadData();
  }

  public onEditStandard(standard: Standards): void {
    this.showDeleteActions = true;
    this.standardsInEdit.set(standard.standardId, this.utilService.deepCopy(standard));
    this.editTriggered.emit(true);
  }

  public onRemoveStandard(standard: Standards): void {
    standard.isMarkedForDelete = true;
    this.showDeleteActions = true;
  }

  public onCancelRemove(standard: Standards): void {
    standard.isMarkedForDelete = false;
    this.showDeleteActions = false;
  }

  public onConfirmRemove(standard: Standards): void {
    this.workOrdersService.removeStandard(this.workOrder.id, standard).pipe(
      takeUntil(this.destroy$)
    ).subscribe(workOrder => {
      this.showDeleteActions = false;
      this.workOrder = workOrder;
      this.notificationService.successMsg('Standards removed successfully');
      this.loadData();
    });
  }

  public onAddStandard(): void {
    if (this.isStandardValid(this.newStandard)) {
      this.workOrdersService.addStandard(this.workOrder.id, this.newStandard)
        .pipe(takeUntil(this.destroy$))
        .subscribe(workOrder => {
          this.workOrder = workOrder;
          this.notificationService.successMsg('Standards added successfully');
          this.newStandard = null;
          this.loadData();
          this.editTriggered.emit(false);
        });
    }
  }

  public onCancelNewStandard(): void {
    this.newStandard = null;
    this.editTriggered.emit(false);
  }

  public onUpdateStandard(standard: Standards): void {
    if (this.isStandardValid(standard)) {
      this.workOrdersService.saveStandard(this.workOrder.id, standard)
        .pipe(takeUntil(this.destroy$))
        .subscribe(workOrder => {
          this.showDeleteActions = false;
          this.workOrder = workOrder;
          this.notificationService.successMsg('Standards updated successfully');
          this.standardsInEdit.delete(standard.standardId);
          this.standardsDataWrapperComponent.populateDataList(workOrder.standards);
          this.editTriggered.emit(false);
        });
    }
  }

  public onCancelUpdate(standard: Standards): void {
    this.showDeleteActions = false;
    const index = this.displayStandards.findIndex(displayStandard => standard.standardId === displayStandard.standardId);
    this.displayStandards[index] = this.standardsInEdit.get(standard.standardId);
    this.standardsInEdit.delete(standard.standardId);
    this.editTriggered.emit(false);
  }

  public onStandardsCodeChange(standard: Standards, event: TextValue): void {
    if (event && !this.utilService.isStringNullOrEmpty(event.value)) {
      standard.regulatoryComplianceCodeRef = this.utilService
        .deepCopy(this.regulatoryComplianceCodeRef.find(codeRef => codeRef.id === event.value));
    } else {
      standard.regulatoryComplianceCodeRef = new RegulatoryComplianceCodeRef();
    }
  }

  public onStandardsSubjectChange(standard: Standards, event: TextValue): void {
    if (event && !this.utilService.isStringNullOrEmpty(event.value)) {
      standard.regulatoryComplianceSubject = event.value;
    } else {
      standard.regulatoryComplianceSubject = '';
    }
  }

  private isStandardValid(standard: Standards): boolean {
    let isValid: boolean = true;
    let errMsg: string = '';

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

  private updatePermissions(): void {
    this.isAllowedToUpdateStandardsElement = this.permissionService.checkElements(ElementConstants.WORK_ORDERS_STANDARDS_UPDATE)
      && this.workOrdersService.isAllowedToEditWorkOrder;
    this.isAllowedToRemoveStandardsDetailsElement = this.permissionService.checkElements(ElementConstants.WORK_ORDERS_STANDARDS_REMOVE)
      && this.workOrdersService.isAllowedToEditWorkOrder;
    this.isAllowedToAddStandardElement = this.permissionService.checkElements(ElementConstants.WORK_ORDERS_STANDARDS_ADD)
      && this.workOrdersService.isAllowedToEditWorkOrder;

    this.updateDataWrapperButtons();
  }

  public determineCodeAndSubjectRequired(): void {
    const classificationType = this.workOrder.classificationTypeRef;
    this.isStandardEntryRequired = classificationType && this.REQUIRED_CLASSIFICATION_TYPES.includes(classificationType.name);
  }
}
