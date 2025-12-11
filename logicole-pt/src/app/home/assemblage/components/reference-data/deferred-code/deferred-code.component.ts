import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {DeferredCode} from '../../../models/deferred-code.model';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {UtilService} from '../../../../../services/util.service';
import {finalize, takeUntil} from 'rxjs/operators';
import {AssemblageLookupApiService} from '../../../services/assemblage-lookup-api.service';
import {DeferredCodeDetailComponent} from './deferred-code-detail/deferred-code-detail.component';
import {NotificationService} from '@lc-services/*';

@Component({
  selector: 'lc-deferred-code',
  templateUrl: './deferred-code.component.html'
})
export class DeferredCodeComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();
  public isLoading: boolean = false;
  public deferredCodes: DeferredCode[] = [];
  public showDetailPanel: boolean = false;
  public selectedDeferredCode: DeferredCode;

  @ViewChild('deferredCodeDetailComponent')
  public deferredCodeDetailComponent: DeferredCodeDetailComponent;
  @ViewChild('deferredCodeWrapper', {static: true})
  public deferredCodeWrapperComponent: LcDataWrapperComponent;

  public wrapperSettings: LcDataWrapperSettings = {
    id: 'deferredCodeWrapper',
    title: 'Deferred Code',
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
      fileName: 'deferredCodes',
      exportAsExcelCsv: false,
    }
  };

  constructor(private assemblageLookupApiService: AssemblageLookupApiService,
              private utilService: UtilService,
              private notificationService: NotificationService) {
  }

  public ngOnInit() {
    this.loadDeferredCodes();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onRefreshClick() {
    this.loadDeferredCodes();
    this.populateDataWrapper();
  }

  private loadDeferredCodes() {
    this.isLoading = true;
    const subscription = this.assemblageLookupApiService.getDeferredCodes()
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        this.deferredCodes = result;
        this.populateDataWrapper();
      });
    subscription.add(() => this.isLoading = false);
  }

  private populateDataWrapper() {
    this.deferredCodeWrapperComponent.populateDataList(this.deferredCodes);
  }

  public dataDisplayUpdated(data: DeferredCode[]) {
      if (data && data.length > 0) {
        this.deferredCodes = data || [];
      }
    }

    public showDetails(deferredCode: DeferredCode) {
    this.selectedDeferredCode = this.utilService.deepCopy(deferredCode);
    this.displayDetailPanel(false);
  }

  private displayDetailPanel(isNewDeferredCode: boolean) {
    if (this.deferredCodeDetailComponent) {
      this.deferredCodeDetailComponent.setType(isNewDeferredCode);
      this.deferredCodeDetailComponent.setVisibility(true);
    }
    this.showDetailPanel = true;
  }

  public addNewDeferredCode() {
    this.selectedDeferredCode = new DeferredCode();
    this.displayDetailPanel(true);
  }

  public hideDetailPanel() {
    this.showDetailPanel = false;
  }

  public submit(deferredCode: DeferredCode) {
    let found: boolean = false;
    const existingDeferredCode = this.deferredCodes.filter(c => (((c.code.toLowerCase() === deferredCode.code.toLowerCase())
      && (c.description.toLowerCase() === deferredCode.description.toLowerCase())) || (c.code.toLowerCase() === deferredCode.code.toLowerCase())));
    if (existingDeferredCode && existingDeferredCode.length) {
      const code = existingDeferredCode[0].code;
      const description = existingDeferredCode[0].description;
      const id = existingDeferredCode[0].id;
      if (code.toLowerCase() === deferredCode.code.toLowerCase() && description.toLowerCase() === deferredCode.description.toLowerCase()) {
        this.notificationService.errorMsgWithHtml('Deferred Code already exists.', 'Error');
        return false;
      } else if (code.toLowerCase() === deferredCode.code.toLowerCase()){
        if (id.toLowerCase() !== deferredCode.id.toLowerCase()) {
          deferredCode.id = id; }
        found = true;
      }
    }
    if (found){
      this.updateDeferredCode(deferredCode);
    }else{
      this.createDeferredCode(deferredCode);
    }
  }

  private updateDeferredCode(deferredCode: DeferredCode) {
    this.isLoading = true;
    const subscription = this.assemblageLookupApiService.updateDeferredCode(deferredCode)
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        this.handleUpdatedDeferredCode(deferredCode, result);
      });
    subscription.add(() => this.isLoading = false);
  }

  private createDeferredCode(deferredCode: DeferredCode) {
    this.isLoading = true;
    const subscription = this.assemblageLookupApiService.createDeferredCode(deferredCode)
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        this.handleUpdatedDeferredCode(deferredCode, result);
      });
    subscription.add(() => this.isLoading = false);
  }

  private handleUpdatedDeferredCode(deferredCode: DeferredCode, newDeferredCodes: DeferredCode[]) {
    this.deferredCodes = newDeferredCodes;
    this.populateDataWrapper();
    const deferred = this.deferredCodes.filter(f => f.code === deferredCode.code && f.description === deferredCode.description)[0] as DeferredCode;
    if (deferred) {
      this.showDetails(deferred);
    }
  }

  public delete(deferredCode: DeferredCode) {
    this.isLoading = true;
    const subscription = this.assemblageLookupApiService.deleteDeferredCode(deferredCode)
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        this.deferredCodes = result;
        this.populateDataWrapper();
        this.hideDetailPanel();
        if (this.deferredCodeDetailComponent) {
          this.deferredCodeDetailComponent.setVisibility(false);
        }
      });
    subscription.add(() => this.isLoading = false);
  }
}
