import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {CommingledCode} from '../../../models/commingled-code.model';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {UtilService} from '../../../../../services/util.service';
import {finalize, takeUntil} from 'rxjs/operators';
import {AssemblageLookupApiService} from '../../../services/assemblage-lookup-api.service';
import {CommingledCodeDetailComponent} from './commingled-code-detail/commingled-code-detail.component';
import {NotificationService} from '@lc-services/*';

@Component({
  selector: 'lc-commingled-code',
  templateUrl: './commingled-code.component.html'
})
export class CommingledCodeComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();
  public isLoading: boolean = false;
  public commingledCodes: CommingledCode[] = [];
  public showDetailPanel: boolean = false;
  public selectedCommingledCode: CommingledCode;

  @ViewChild('commingledCodeDetailComponent', {static: false})
  public commingledCodeDetailComponent: CommingledCodeDetailComponent;
  @ViewChild('commingledCodeWrapper', {static: true})
  public commingledCodeWrapperComponent: LcDataWrapperComponent;

  public wrapperSettings: LcDataWrapperSettings = {
    id: 'commingledCodeWrapper',
    title: 'Commingled Code',
    headerButtons: [],
    dataFields: [
      {label: 'Code', name: 'code', sortable: true, filterable: true, exportable: true},
      {label: 'Description', name: 'description', sortable: true, filterable: true, exportable: true},
      {label: 'Managed By', name: 'managedByNodeRef.name', sortable: true, filterable: true, exportable: true}
    ],
    sortSettings: {
      sortFields: [
        {name: 'code', label: 'Code'},
        {name: 'description', label: 'Description'},
        {name: 'managedByNodeRef.name', label: 'Managed By'}
      ],
      sortDirection: '',
      defaultSortField: 'code'
    },
    paginationSettings: {
      itemsPerPage: 25
    },
    showRefresh: true,
    exportSettings: {
      columns: [
        {
          header: 'Code',
          fieldName: 'code'
        },
        {
          header: 'Description',
          fieldName: 'description'
        },
        {
          header: 'Managed By',
          fieldName: 'managedByNodeRef.name'
        }
      ],
      generateHeaders: true,
      fileName: 'commingledCodes',
      exportAsExcelCsv: false,
    }
  };

  constructor(private assemblageLookupApiService: AssemblageLookupApiService,
              private utilService: UtilService,
              private notificationService: NotificationService) {
  }

  public ngOnInit() {
    this.loadCommingledCodes();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onRefreshClick() {
    this.loadCommingledCodes();
    this.populateDataWrapper();
  }

  private loadCommingledCodes() {
    this.isLoading = true;
    const subscription = this.assemblageLookupApiService.getCommingledCodes()
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        this.commingledCodes = result;
        this.populateDataWrapper();
      });
    subscription.add(() => this.isLoading = false);
  }

  private populateDataWrapper() {
    this.commingledCodeWrapperComponent.populateDataList(this.commingledCodes);
  }

  public dataDisplayUpdated(data: CommingledCode[]) {
    if (data && data.length > 0) {
      this.commingledCodes = data || [];
    }
  }

  public showDetails(commingledCode: CommingledCode) {
    this.selectedCommingledCode = this.utilService.deepCopy(commingledCode);
    this.displayDetailPanel(false);
  }

  private displayDetailPanel(isNewCommingledCode: boolean) {
    if (this.commingledCodeDetailComponent) {
      this.commingledCodeDetailComponent.setType(isNewCommingledCode);
      this.commingledCodeDetailComponent.setVisibility(true);
    }
    this.showDetailPanel = true;
  }

  public addNewCommingledCode() {
    this.selectedCommingledCode = new CommingledCode();
    this.displayDetailPanel(true);
  }

  public hideDetailPanel() {
    this.showDetailPanel = false;
  }

  public submit(commingledCode: CommingledCode) {
    let found: boolean = false;
    const existingCommingledCode = this.commingledCodes.filter(c => (((c.code.toLowerCase() === commingledCode.code.toLowerCase())
      && (c.description.toLowerCase() === commingledCode.description.toLowerCase())) || (c.code.toLowerCase() === commingledCode.code.toLowerCase())));
    if (existingCommingledCode && existingCommingledCode.length) {
      const code = existingCommingledCode[0].code;
      const description = existingCommingledCode[0].description;
      const id = existingCommingledCode[0].id;
      if (code.toLowerCase() === commingledCode.code.toLowerCase() && description.toLowerCase() === commingledCode.description.toLowerCase()) {
        this.notificationService.errorMsgWithHtml('Commingled Code already exists.', 'Error');
        return false;
      } else if (code.toLowerCase() === commingledCode.code.toLowerCase()){
        if (id.toLowerCase() !== commingledCode.id.toLowerCase()) {
          commingledCode.id = id; }
        found = true;
      }
    }
    if (found){
      this.updateCommingledCode(commingledCode);
    }else{
      this.createCommingledCode(commingledCode);
    }
  }

  private updateCommingledCode(commingledCode: CommingledCode) {
    this.isLoading = true;
    const subscription = this.assemblageLookupApiService.updateCommingledCode(commingledCode)
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        this.handleUpdatedCommingledCode(commingledCode, result);
      });
    subscription.add(() => this.isLoading = false);
  }

  private createCommingledCode(commingledCode: CommingledCode) {
    this.isLoading = true;
    const subscription = this.assemblageLookupApiService.createCommingledCode(commingledCode)
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        this.handleUpdatedCommingledCode(commingledCode, result);
      });
    subscription.add(() => this.isLoading = false);
  }

  private handleUpdatedCommingledCode(commingledCode: CommingledCode, newCommingledCodes: CommingledCode[]) {
    this.commingledCodes = newCommingledCodes;
    this.populateDataWrapper();
    const commingled = this.commingledCodes.filter(f => f.code === commingledCode.code && f.description === commingledCode.description)[0] as CommingledCode;
    if (commingled) {
      this.showDetails(commingled);
    }
  }

  public delete(commingledCode: CommingledCode) {
    this.isLoading = true;
    const subscription = this.assemblageLookupApiService.deleteCommingledCode(commingledCode)
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        this.commingledCodes = result;
        this.populateDataWrapper();
        this.hideDetailPanel();
        if (this.commingledCodeDetailComponent) {
          this.commingledCodeDetailComponent.setVisibility(false);
        }
      });
    subscription.add(() => this.isLoading = false);
  }
}
