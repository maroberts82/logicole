import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBoxComponent} from '@lc-common-components';
import {MessageBoxConfiguration, OrganizationRef} from '@lc-app-models';
import {takeUntil} from 'rxjs/operators';
import {LoginService} from '@lc-services/*';
import {PermissionService} from '../../../../../../services/permission.service';
import {ClassificationTypeRef} from '../../../../../work-orders/models/classification-type-ref.model';
import {WorkOrdersService} from '../../../../../work-orders/services/work-orders.service';
import {ElementConstants} from '@lc-constants/*';

@Component({
  selector: 'lc-classification-type',
  templateUrl: './classification-type.component.html'
})
export class ClassificationTypeComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();
  private userId: string;

  public lookupTypeText = 'Classification Type';
  public loadingData: boolean = false;
  public lookups: Array<ClassificationTypeRef>;
  public editLookups: Array<ClassificationTypeRef>;
  public editRow: ClassificationTypeRef = null;
  public lookup: ClassificationTypeRef = null;
  public lookupForDeletion: ClassificationTypeRef = new ClassificationTypeRef();
  public lookupTitleText = `Add ${this.lookupTypeText}`;
  public updateElement: string = ElementConstants.WORK_ORDERS_REFERENCE_DATA_UPDATE;
  public createElement: string = ElementConstants.WORK_ORDERS_REFERENCE_DATA_CREATE;
  public hasUpdateElement: boolean;


  @ViewChild('messageBox', { static: true })
  public messageBox: LcMessageBoxComponent;
  public messageConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false
  };


  @ViewChild('workOrderLookupWrapper', { static: true })
  public lookupWrapperComponent: LcDataWrapperComponent;

  public wrapperSettings: LcDataWrapperSettings = {
    id: 'lookupWrapper',
    title: 'Classification Type',
    dataFields: [
      {name: 'name', label: 'Name', sortable: true, filterable: true, exportable: true},
      {name: 'managedByNodeRef.name', label: 'Managed By', sortable: true, filterable: true, exportable: true}

    ],
    exportSettings: {
      columns: [
        {header: 'Name', fieldName: 'name'},
        {header: 'Managed By', fieldName: 'managedByNodeRef.name'}

      ],
      generateHeaders: true,
      fileName: 'classificationTypesLookups',
      exportAsExcelCsv: false
    },
    paginationSettings: {
      itemsPerPage: 200
    }
  };
  public classificationPagingSelections: Array<number> = [25, 50, 100, 200, 500];

  constructor(private workOrdersService: WorkOrdersService, private loginService: LoginService, private permissionService: PermissionService) { }

  public ngOnInit() {
    this.userId = this.loginService.getCurrentUser().profile.currentNodeRef.id;
    if (this.permissionService.checkElements(this.updateElement)) {
      this.hasUpdateElement = true;
    }
    this.getAllLookups();
  }

  public trackLookups(index: number, record: ClassificationTypeRef) {
    return record.id;
  }

  public isEditingThisRow(record: ClassificationTypeRef): boolean {
    return this.editRow && this.editRow.id === record.id;
  }

  public isEditingAnyRow(): boolean {
    return this.editRow !== null;
  }

  public editClicked(record: ClassificationTypeRef): void {
    this.editRow = record;
    this.editLookups = this.lookups.map(obj => new ClassificationTypeRef(obj));
  }

  public saveClicked(lookup: ClassificationTypeRef): void {
    this.saveLookup(lookup);
  }

  public cancelClicked(): void {
    this.lookups = this.editLookups;
    this.editRow = null;
  }

  public getAllLookups(): void {
    this.loadingData = true;
    this.workOrdersService.getClassificationTypeRefs()
      .pipe(takeUntil(this.destroy$))
     .subscribe(lookups => {
       this.lookups = lookups;
       this.populateDataWrapper();
        this.loadingData = false;
     });
  }

  public populateDataWrapper() {
    this.lookupWrapperComponent.populateDataList(this.lookups);
  }

  public dataDisplayUpdated(data: ClassificationTypeRef[]): void {
    this.lookups = data || [];
  }


  public setDeletionLookup(lookup: ClassificationTypeRef) {
    this.lookupForDeletion = lookup;
    this.messageBox.showDialog();
  }

  public confirmDeletion(value) {
    if (value === 'Yes') {
      this.deleteLookup(this.lookupForDeletion);
    } else {
      this.lookupForDeletion = new ClassificationTypeRef();
    }
  }

  private deleteLookup(record: ClassificationTypeRef) {
    this.loadingData = true;
    this.workOrdersService.deleteClassificationType(record)
     .pipe(takeUntil(this.destroy$))
     .subscribe(_ => {
       this.getAllLookups();
       this.loadingData = false;
     });
  }



  public saveLookup(lookup: ClassificationTypeRef): void {
    this.loadingData = true;
    this.workOrdersService.updateClassificationType(lookup)
     .pipe(takeUntil(this.destroy$))
     .subscribe(_ => {
       this.editRow = null;
       this.editLookups = null;
       this.loadingData = false;
     });
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public addLookup() {
    this.lookup = new ClassificationTypeRef();
  }

  public addingLookup(): boolean {
    return this.lookup === null;
  }

  public saveNewLookup() {
    this.loadingData = true;
    this.workOrdersService.addClassificationType(this.lookup)
      .pipe(takeUntil(this.destroy$))
      .subscribe((val) => {
        this.lookup = null;
        this.getAllLookups();
        this.loadingData = false;
      });

  }

  public cancelSaveNewLookup() {
    this.lookup = null;
  }

  public getDeletionConfirmationMessage(): string {
    return `Are you sure you want to delete ${this.lookupForDeletion.name}`;
  }

  public hasManagePermission(managedByNodeRef: OrganizationRef): boolean {
    return managedByNodeRef && managedByNodeRef.id === this.userId;
  }

}
