import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBoxComponent} from '@lc-common-components';
import {RequirementLookupApiService} from '../../../../services/requirements-lookup-api.service';
import {RequirementCode} from '../../../../requirements/models/requirement-code.model';
import {MessageBoxConfiguration, OrganizationRef} from '@lc-app-models';
import {LoginService} from '@lc-services/*';
import {ElementConstants} from '../../../../../../constants';

@Component( {
  selector: 'lc-requirement-code',
  templateUrl: './requirement-code.component.html',
  styles: []
})

export class RequirementCodeComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public lookupTypeText = 'Requirement Code';
  public loadingData: boolean = false;
  public lookups: Array<RequirementCode>;
  public editLookups: Array<RequirementCode>;
  public editRow: RequirementCode = null;
  public lookup: RequirementCode = null;
  public lookupForDeletion: RequirementCode = new RequirementCode();
  public lookupTitleText = `Add ${this.lookupTypeText}`;
  public requirementCodePagingSelections: Array<number> = [25, 50, 100, 200, 500];
  public editElement: string = ElementConstants.REAL_PROPERTY_REFERENCE_DATA_REQUIREMENTS_UPDATE;

  @ViewChild('messageBox', { static: true })
  public messageBox: LcMessageBoxComponent;
  public messageConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false
  };

  @ViewChild('requirementCodeLookupWrapper', { static: true })
  public lookupWrapperComponent: LcDataWrapperComponent;

  public wrapperSettings: LcDataWrapperSettings = {
    id: 'lookupWrapper',
    title: 'Requirement Code',
    dataFields: [
      {name: 'code', label: 'Code', sortable: true, filterable: true, exportable: true},
      {name: 'description', label: 'Description', sortable: true, filterable: true, exportable: true},
      {name: 'managedByNodeRef.name', label: 'Managed By', sortable: true, filterable: true, exportable: true}
    ],
    exportSettings: {
      columns: [
        {header: 'Code', fieldName: 'code'},
        {header: 'Description', fieldName: 'description'},
        {header: 'Managed By', fieldName: 'managedByNodeRef.name'}
      ],
      generateHeaders: true,
      fileName: 'requirementCodeLookups',
      exportAsExcelCsv: false
    },
    paginationSettings: {
      itemsPerPage: 200
    }
  };

  constructor(private requirementLookupApiService: RequirementLookupApiService, private loginService: LoginService) { }

   public ngOnInit() {
     this.getAllLookups();
   }

   public populateDataWrapper() {
     this.lookupWrapperComponent.populateDataList(this.lookups);
   }

   public dataDisplayUpdated(data: RequirementCode[]): void {
     this.lookups = data || [];
   }

   public trackLookups(index: number, record: RequirementCode) {
     return record.id;
   }

   public isEditingThisRow(record: RequirementCode): boolean {
     return this.editRow && this.editRow.id === record.id;
   }

   public isEditingAnyRow(): boolean {
     return this.editRow !== null;
   }

   public editClicked(record: RequirementCode): void {
     this.editRow = record;
     this.editLookups = this.lookups.map(obj => new RequirementCode(obj));
   }

   public saveClicked(lookup: RequirementCode): void {
     this.saveLookup(lookup);
   }

   public cancelClicked(): void {
    this.lookups = this.editLookups;
    this.editRow = null;
   }

   public getAllLookups(): void {
     this.loadingData = true;
     this.requirementLookupApiService.getAllRequirementCodes()
       .pipe(takeUntil(this.destroy$))
       .subscribe(lookups => {
         this.lookups = lookups;
         this.checkManagedByNulls();
         this.populateDataWrapper();
         this.loadingData = false;
       });
   }

   public setDeletionLookup(lookup: RequirementCode) {
     this.lookupForDeletion = lookup;
     this.messageBox.showDialog();
   }

   public confirmDeletion(value){
     if (value === 'Yes'){
       this.deleteLookup(this.lookupForDeletion);
     } else {
       this.lookupForDeletion = new RequirementCode();
     }
   }

   public deleteLookup(record: RequirementCode) {
     this.loadingData = true;
     this.requirementLookupApiService.deleteRequirementCode(record.id)
       .pipe(takeUntil(this.destroy$))
       .subscribe((val) => {
         this.getAllLookups();
         this.loadingData = false;
       });
   }

   public saveLookup(lookup: RequirementCode): void {
     this.loadingData = true;
     this.requirementLookupApiService.updateRequirementCode(lookup)
       .pipe(takeUntil(this.destroy$))
       .subscribe((val) => {
         this.editRow = null;
         this.editLookups = null;
         this.loadingData = false;
       });
   }

   public ngOnDestroy(): void {
     this.destroy$.next(true);
     this.destroy$.complete();
   }

   public addLookup(){
     this.lookup = new RequirementCode();
   }

   public addingLookup(): boolean {
     return this.lookup === null;
   }

   public saveNewLookup() {
     this.loadingData = true;
     this.requirementLookupApiService.createRequirementCode(this.lookup)
       .pipe(takeUntil(this.destroy$))
       .subscribe( (val) => {
         this.lookup = null;
         this.getAllLookups();
         this.loadingData = false;
       });
   }

   public cancelSaveNewLookup() {
     this.lookup = null;
   }

   public getDeletionConfirmationMessage(): string {
     return `Are you sure you want to delete ${this.lookupForDeletion.code}`;
   }

  public hasManagePermission(managedByNodeRef: OrganizationRef): boolean {
    return managedByNodeRef && managedByNodeRef.id === this.loginService.getCurrentUserProfileNodeRefId();
  }

  private checkManagedByNulls() {
    if (this.lookups != null) {}
      this.lookups.forEach((lookup) => {
        if (lookup.managedByNodeRef === null) {
          lookup.managedByNodeRef = new OrganizationRef();
        }
      });
  }
}

