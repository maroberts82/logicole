import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {ButtonTypeEnum, LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBox2Component} from '@lc-common-components';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {ElementConstants} from '@lc-constants/*';
import {TagManagementService} from '../../services/tag-management.service';
import {Tag} from '../../models/tag.model';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {LoginService, NotificationService} from '@lc-services/*';
import {TagManagementApiService} from '../../services/tag-management-api.service';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../../services/util.service';
import {MessageBoxConfiguration} from '@lc-app-models';
import {ElementUtilitiesConstants} from '../../../constants/element-utilities.constants';
import {PermissionService} from '../../../../../services/permission.service';

@Component({
  selector: 'lc-tag-management-list',
  templateUrl: './tag-management.component.html'
})
export class TagManagementComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public maxRecordInfoMessage: string = 'Too many items have been found, please refine your search';

  public totalRecordCount: number;
  public tagSearchResults: Array<Tag> = [];
  public isSearchLoading: boolean = false;
  public searchButtonClicked: boolean = false;

  public currentNodeId: string;
  public isRootUser: boolean = false;

  public canCreate: boolean = false;
  public canDelete: boolean = false;
  public canEdit: boolean = false;

  public businessAreaOptions: string[] = [];
  public selectedBusinessArea: string;
  public isBusinessAreaOptionsLoading: boolean = false;

  public tagCopy: Tag = new Tag();
  public tagNew: boolean = false;
  private tagToDelete: Tag;
  public showTagCard: boolean = false;
  public title: string;

  @ViewChild('tagForm') public tagForm: NgForm;

  @ViewChild('tagDataWrapper')
  private tagDataWrapper: LcDataWrapperComponent;
  public tagWrapperSettings: LcDataWrapperSettings = {
    id: 'tagSearchResultsWrapper',
    title: 'Tags',
    titleIcon: 'fas fa-tags',
    showRefresh: true,
    paginationSettings: {itemsPerPage: 25},
    dataFields: [
      {name: 'name', label: 'Tag', sortable: true, filterable: true, exportable: true},
      {name: 'businessArea', label: 'Business Area', sortable: true, filterable: true, exportable: true},
      {name: 'tagManagedByNodeRef.name', label: 'Managed By', sortable: true, filterable: true, exportable: true}
    ],
    exportSettings: {
      columns: [
        {header: 'Tag', fieldName: 'name'},
        {header: 'Business Area', fieldName: 'businessArea'},
        {header: 'Managed By', fieldName: 'tagManagedByNodeRef.name'}
      ],
      fileName: 'tagSearchResults',
      generateHeaders: true,
      exportAsExcelCsv: false,
    }
  };

  public confirmDeleteTagBoxConfig: MessageBoxConfiguration = {
    showButtons: 'showYesNoButtons',
    modalSize: 'small',
    allowBackdropClickToClose: false
  };

  @ViewChild(LcDataWrapperComponent, { static: true }) public dataWrapperComponent: LcDataWrapperComponent;
  @ViewChild('confirmDeleteTagBox', {static: true}) public confirmDeleteTagBox: LcMessageBox2Component;

  constructor(private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private loginService: LoginService,
              private permissionService: PermissionService,
              private tagManagementApiService: TagManagementApiService,
              public tagManagementService: TagManagementService,
              public utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.checkPermissions();
    this.getCurrentNodeId();
    this.determineIfRootUser();
    this.getBusinessAreas();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private checkPermissions() {
    if (this.permissionService.checkElements(ElementUtilitiesConstants.TAG_MANAGEMENT_CREATE)){
      this.canCreate = true;
    }
    if (this.permissionService.checkElements(ElementUtilitiesConstants.TAG_MANAGEMENT_DELETE)){
      this.canDelete = true;
    }
    if (this.permissionService.checkElements(ElementUtilitiesConstants.TAG_MANAGEMENT_EDIT)){
      this.canEdit = true;
    }
  }

  private getBusinessAreas(): void {
    this.isBusinessAreaOptionsLoading = true;
    this.tagManagementApiService.getBusinessAreas().pipe(
      takeUntil(this.destroy$), finalize(() => {
        this.isBusinessAreaOptionsLoading = false; }))
      .subscribe((options: string[]) => {
      this.businessAreaOptions = options;
    });
  }

  public onSelectedBusinessAreaChanged(): void {
    if (this.selectedBusinessArea) {
      this.tagWrapperSettings.title = this.selectedBusinessArea + ' Tags';
      this.loadTags();
    }
  }

  public loadTags(): void {
    this.tagManagementService.getAllTags(this.selectedBusinessArea).pipe(takeUntil(this.destroy$)).subscribe((results) => {
      this.totalRecordCount = results.length;
      this.tagSearchResults = results;
      this.tagDataWrapper.populateDataList(this.tagSearchResults);
    });
  }

  public dataDisplayUpdated(data): void {
    this.tagSearchResults = data;
  }

  public createTag(): void {
    this.tagNew = true;
    this.title = 'New Tag';
    this.tagCopy = new Tag();
    this.showTagCard = true;
  }

  public cancel(): void {
    this.showTagCard = false;
  }

  public saveTag(): void {
    if (this.tagForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.tagForm));
    } else {
      if (this.tagNew) {
        this.addTag();
      } else {
        this.updateTag();
      }
    }
  }

  public addTag(): void {
    this.tagCopy.businessArea = this.selectedBusinessArea;
    this.tagManagementService.addTag(this.tagCopy).pipe(takeUntil(this.destroy$)).subscribe(() => {
      this.showTagCard = false;
      this.loadTags();
      this.notificationService.successMsg('Tag was successfully created.');
    });
  }

  public updateTag(): void {
    this.tagManagementService.updateTag(this.tagCopy).pipe(takeUntil(this.destroy$)).subscribe(() => {
      this.showTagCard = false;
      this.loadTags();
      this.notificationService.successMsg('Tag was successfully saved.');
    });
  }

  public onConfirmDeleteTag(tag: Tag): void {
    this.tagToDelete = tag;
    this.confirmDeleteTagBox.showDialog();
  }

  public onConfirmDeleteTagBox(action: ButtonTypeEnum) {
    switch (action) {
      case ButtonTypeEnum.Yes:
        this.deleteTag(this.tagToDelete);
        break;
      case ButtonTypeEnum.No:
        this.confirmDeleteTagBox.hideDialog();
        this.tagToDelete = null;
        break;
    }
  }

  private deleteTag(tag: Tag): void {
    this.tagManagementService.deleteTag(tag)
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => {
          this.confirmDeleteTagBox.hideDialog();
          this.tagToDelete = null;
        })
      )
      .subscribe(() => {
        this.loadTags();
    });
  }

  public showMaxRecordInfoMessage(): boolean {
    return this.totalRecordCount > this.tagManagementService.maxRecordCount;
  }

  public trackTags(index: number, tag: Tag): string {
    return tag.id;
  }

  public viewTagDetails(tag: Tag): void {
    this.tagNew = false;
    this.tagCopy = this.utilService.deepCopy(tag);
    this.title = 'Edit Tag';
    this.showTagCard = true;
  }

  private getCurrentNodeId(): void {
    this.currentNodeId = this.loginService.getCurrentUser().profile.currentNodeRef.id;
  }

  private determineIfRootUser(): void {
    this.tagManagementApiService.determineIfRootUser().pipe(takeUntil(this.destroy$)).subscribe(isRootUser => {
      this.isRootUser = isRootUser;
    });
  }

}
