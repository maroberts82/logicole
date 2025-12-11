import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {CriticalCode} from '../../../models/critical-code.model';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {UtilService} from '../../../../../services/util.service';
import {finalize, takeUntil} from 'rxjs/operators';
import {AssemblageLookupApiService} from '../../../services/assemblage-lookup-api.service';
import {CriticalCodeDetailComponent} from './critical-code-detail/critical-code-detail.component';
import {NotificationService} from '@lc-services/*';

@Component({
  selector: 'lc-critical-code',
  templateUrl: './critical-code.component.html'
})
export class CriticalCodeComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();
  public isLoading: boolean = false;
  public criticalCodes: CriticalCode[] = [];
  public showDetailPanel: boolean = false;
  public selectedCriticalCode: CriticalCode;

  @ViewChild('criticalCodeDetailComponent')
  public criticalCodeDetailComponent: CriticalCodeDetailComponent;
  @ViewChild('criticalCodeWrapper', {static: true})
  public criticalCodeWrapperComponent: LcDataWrapperComponent;

  public wrapperSettings: LcDataWrapperSettings = {
    id: 'criticalCodeWrapper',
    title: 'Critical Code',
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
      fileName: 'criticalCodes',
      exportAsExcelCsv: false,
    }
  };

  constructor(private assemblageLookupApiService: AssemblageLookupApiService,
              private utilService: UtilService,
              private notificationService: NotificationService) {
  }

  public ngOnInit() {
    this.loadCriticalCodes();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onRefreshClick() {
    this.loadCriticalCodes();
    this.populateDataWrapper();
  }

  private loadCriticalCodes() {
    this.isLoading = true;
    const subscription = this.assemblageLookupApiService.getCriticalCodes()
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        this.criticalCodes = result;
        this.populateDataWrapper();
      });
    subscription.add(() => this.isLoading = false);
  }

  private populateDataWrapper() {
    this.criticalCodeWrapperComponent.populateDataList(this.criticalCodes);
  }

  public dataDisplayUpdated(data: CriticalCode[]) {
      if (data && data.length > 0) {
        this.criticalCodes = data || [];
      }
    }

    public showDetails(criticalCode: CriticalCode) {
    this.selectedCriticalCode = this.utilService.deepCopy(criticalCode);
    this.displayDetailPanel(false);
  }

  private displayDetailPanel(isNewCriticalCode: boolean) {
    if (this.criticalCodeDetailComponent) {
      this.criticalCodeDetailComponent.setType(isNewCriticalCode);
      this.criticalCodeDetailComponent.setVisibility(true);
    }
    this.showDetailPanel = true;
  }

  public addNewCriticalCode() {
    this.selectedCriticalCode = new CriticalCode();
    this.displayDetailPanel(true);
  }

  public hideDetailPanel() {
    this.showDetailPanel = false;
  }

  public submit(criticalCode: CriticalCode) {
    let found: boolean = false;
    const existingCriticalCode = this.criticalCodes.filter(c => (((c.code.toLowerCase() === criticalCode.code.toLowerCase())
      && (c.description.toLowerCase() === criticalCode.description.toLowerCase())) || (c.code.toLowerCase() === criticalCode.code.toLowerCase())));
    if (existingCriticalCode && existingCriticalCode.length) {
      const code = existingCriticalCode[0].code;
      const description = existingCriticalCode[0].description;
      const id = existingCriticalCode[0].id;
      if (code.toLowerCase() === criticalCode.code.toLowerCase() && description.toLowerCase() === criticalCode.description.toLowerCase()) {
        this.notificationService.errorMsgWithHtml('Critical Code already exists.', 'Error');
        return false;
      } else if (code.toLowerCase() === criticalCode.code.toLowerCase()){
        if (id.toLowerCase() !== criticalCode.id.toLowerCase()) {
          criticalCode.id = id; }
        found = true;
      }
    }
    if (found){
      this.updateCriticalCode(criticalCode);
    }else{
      this.createCriticalCode(criticalCode);
    }
  }

  private updateCriticalCode(criticalCode: CriticalCode) {
    this.isLoading = true;
    const subscription = this.assemblageLookupApiService.updateCriticalCode(criticalCode)
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        this.handleUpdatedCriticalCode(criticalCode, result);
      });
    subscription.add(() => this.isLoading = false);
  }

  private createCriticalCode(criticalCode: CriticalCode) {
    this.isLoading = true;
    const subscription = this.assemblageLookupApiService.createCriticalCode(criticalCode)
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        this.handleUpdatedCriticalCode(criticalCode, result);
      });
    subscription.add(() => this.isLoading = false);
  }

  private handleUpdatedCriticalCode(criticalCode: CriticalCode, newCriticalCodes: CriticalCode[]) {
    this.criticalCodes = newCriticalCodes;
    this.populateDataWrapper();
    const critical = this.criticalCodes.filter(f => f.code === criticalCode.code && f.description === criticalCode.description)[0] as CriticalCode;
    if (critical) {
      this.showDetails(critical);
    }
  }

  public delete(criticalCode: CriticalCode) {
    this.isLoading = true;
    const subscription = this.assemblageLookupApiService.deleteCriticalCode(criticalCode)
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        this.criticalCodes = result;
        this.populateDataWrapper();
        this.hideDetailPanel();
        if (this.criticalCodeDetailComponent) {
          this.criticalCodeDetailComponent.setVisibility(false);
        }
      });
    subscription.add(() => this.isLoading = false);
  }
}
