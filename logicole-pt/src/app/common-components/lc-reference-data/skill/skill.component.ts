import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {LcDataWrapperComponent} from '../../lc-data-wrapper/lc-data-wrapper.component';
import {LcDataWrapperSettings} from '../../lc-data-wrapper/model/lc-data-wrapper-settings';
import {LcMessageBoxComponent} from '../../panels/lc-message-box/lc-message-box.component';
import {SkillRef} from '../../../home/asset/maintenance-procedures/models/skill-ref.model';
import {LoggerService} from '@lc-logger-service';
import {MessageBoxConfiguration, OrganizationRef} from '@lc-app-models';
import {MaintenanceProceduresApiService} from '../../../home/asset/maintenance-procedures/services/maintenance-procedures-api.service';
import {LoginService} from '@lc-services/*';
import {PermissionService} from '../../../services/permission.service';
import {ElementConstants} from '@lc-constants/*';

@Component({
  selector: 'lc-skill',
  templateUrl: './skill.component.html'
})
export class SkillComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public lookupTypeText = 'Shop';
  public loadingData: boolean = false;
  public lookups: Array<SkillRef>;
  public editLookups: Array<SkillRef>;
  public editRow: SkillRef = null;
  public lookup: SkillRef = null;
  public tempOrgRef = new OrganizationRef();
  public lookupForDeletion: SkillRef = new SkillRef();
  public lookupTitleText = `Add ${this.lookupTypeText}`;
  public canCreate: boolean;
  public canEdit: boolean;
  private createElement: string = ElementConstants.ASSET_REFERENCE_DATA_CREATE;
  private editElement: string = ElementConstants.ASSET_REFERENCE_DATA_EDIT;

  @ViewChild('messageBox', { static: true }) public messageBox: LcMessageBoxComponent;
  public messageConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false
  };


  @ViewChild('skillsLookupWrapper', { static: true })
  public lookupWrapperComponent: LcDataWrapperComponent;

  public wrapperSettings: LcDataWrapperSettings = {
    id: 'lookupWrapper',
    title: 'Shops',
    dataFields: [
      {name: 'name', label: 'Name', sortable: true, filterable: true, exportable: true},
      {name: 'authoritativeCode', label: 'Authoritative Code', sortable: true, filterable: true, exportable: true},
      { name: 'managedByNodeRef.name', label: 'Managed By', sortable: true, filterable: true, exportable: true}

    ],
    exportSettings: {
      columns: [
        {header: 'Name', fieldName: 'name'},
        {header: 'Authoritative Code', fieldName: 'authoritativeCode'},
        {header: 'Managed By', fieldName: 'managedByNodeRef.name'}

      ],
      generateHeaders: true,
      fileName: 'skillLookups',
      exportAsExcelCsv: false
    },
    paginationSettings: {
      itemsPerPage: 25
    }
  };

  constructor(private assetMaintenanceProceduresApiService: MaintenanceProceduresApiService,
              private permissionService: PermissionService,
              private loggerService: LoggerService,
              private loginService: LoginService) { }

  public ngOnInit() {
    this.getAllLookups();
    this.canCreate = this.permissionService.checkElements(this.createElement);
    this.canEdit = this.permissionService.checkElements(this.editElement);
  }

  public trackLookups(index: number, record: SkillRef) {
    return record.id;
  }

  public isEditingThisRow(record: SkillRef): boolean {
    return this.editRow && this.editRow.id === record.id;
  }

  public isEditingAnyRow(): boolean {
    return this.editRow !== null;
  }

  public editClicked(record: SkillRef): void {
    this.editRow = record;
    this.editLookups = this.lookups.map(obj => new SkillRef(obj));
  }

  public saveClicked(lookup: SkillRef): void {
    this.saveLookup(lookup);
  }

  public cancelClicked(): void {
    this.lookups = this.editLookups;
    this.editRow = null;
  }

  public getAllLookups(): void {
    this.loadingData = true;
    this.assetMaintenanceProceduresApiService.getAllSkills()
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

  public dataDisplayUpdated(data: SkillRef[]): void {
    this.lookups = data || [];
  }


  public setDeletionLookup(lookup: SkillRef) {
    this.lookupForDeletion = lookup;
    this.messageBox.showDialog();
  }

  public confirmDeletion(value) {
    if (value === 'Yes') {
      this.deleteLookup(this.lookupForDeletion);
    } else {
      this.lookupForDeletion = new SkillRef();
    }
  }

  private deleteLookup(record: SkillRef) {
    this.loadingData = true;
    this.assetMaintenanceProceduresApiService.deleteSkill(record)
      .pipe(takeUntil(this.destroy$))
      .subscribe(_ => {
        this.getAllLookups();
        this.loadingData = false;
      });
  }



  public saveLookup(lookup: SkillRef): void {
    this.loadingData = true;
    this.assetMaintenanceProceduresApiService.updateSkill(lookup)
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
    this.lookup = new SkillRef();
  }

  public addingLookup(): boolean {
    return this.lookup === null;
  }

  public saveNewLookup() {
    this.loadingData = true;
    this.assetMaintenanceProceduresApiService.addSkill(this.lookup)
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

  public canEditByManagedByNode(lookup: SkillRef){
    if (lookup.managedByNodeRef.id === this.loginService.getCurrentUser().profile.currentNodeRef.id) {
      return true;
    } else {
      return false;
    }
  }


}
