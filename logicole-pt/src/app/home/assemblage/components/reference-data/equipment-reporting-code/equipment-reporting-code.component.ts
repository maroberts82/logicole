import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {UtilService} from '../../../../../services/util.service';
import {finalize, takeUntil} from 'rxjs/operators';
import {AssemblageLookupApiService} from '../../../services/assemblage-lookup-api.service';
import {EquipmentReportingCodeDetailComponent} from './equipment-reporting-code-detail/equipment-reporting-code-detail.component';
import {NotificationService} from '@lc-services/*';
import {EquipmentReportingCode} from '../../../models/equipment-reporting-code.model';

@Component({
  selector: 'lc-equipment-reporting-code',
  templateUrl: './equipment-reporting-code.component.html'
})
export class EquipmentReportingCodeComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();
  public isLoading: boolean = false;
  public equipmentReportingCodes: EquipmentReportingCode[] = [];
  public showDetailPanel: boolean = false;
  public selectedEquipmentReportingCode: EquipmentReportingCode;

  @ViewChild('equipmentReportingCodeDetailComponent')
  public equipmentReportingCodeDetailComponent: EquipmentReportingCodeDetailComponent;
  @ViewChild('equipmentReportingCodeWrapper', {static: true})
  public equipmentReportingCodeWrapperComponent: LcDataWrapperComponent;

  public wrapperSettings: LcDataWrapperSettings = {
    id: 'equipmentReportingCodeWrapper',
    title: 'Equipment Readiness Code',
    headerButtons: [],
    dataFields: [
      {label: 'Code', name: 'code', sortable: true, filterable: true, exportable: true},
      {label: 'Description', name: 'text', sortable: true, filterable: true, exportable: true},
      {label: 'Managed By', name: 'managedByNodeRef.name', sortable: true, filterable: true, exportable: true}
    ],
    sortSettings: {
      sortFields: [
        {name: 'code', label: 'Code'},
        {name: 'text', label: 'Description'},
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
          fieldName: 'text'
        },
        {
          header: 'Managed By',
          fieldName: 'managedByNodeRef.name'
        }
      ],
      generateHeaders: true,
      fileName: 'equipmentReadinessCodes',
      exportAsExcelCsv: false,
    }
  };

  constructor(private assemblageLookupApiService: AssemblageLookupApiService,
              private utilService: UtilService,
              private notificationService: NotificationService) {
  }

  public ngOnInit() {
    this.loadEquipmentReportingCodes();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onRefreshClick() {
    this.loadEquipmentReportingCodes();
    this.populateDataWrapper();
  }

  private loadEquipmentReportingCodes() {
    this.isLoading = true;
    const subscription = this.assemblageLookupApiService.getEquipmentReportingCodesAll()
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        this.equipmentReportingCodes = result;
        this.populateDataWrapper();
      });
    subscription.add(() => this.isLoading = false);
  }

  private populateDataWrapper() {
    this.equipmentReportingCodeWrapperComponent.populateDataList(this.equipmentReportingCodes);
  }

  public dataDisplayUpdated(data: EquipmentReportingCode[]) {
      if (data && data.length > 0) {
        this.equipmentReportingCodes = data || [];
      }
    }

    public showDetails(equipmentReportingCode: EquipmentReportingCode) {
    this.selectedEquipmentReportingCode = this.utilService.deepCopy(equipmentReportingCode);
    this.displayDetailPanel(false);
  }

  private displayDetailPanel(isNewEquipmentReportingCode: boolean) {
    if (this.equipmentReportingCodeDetailComponent) {
      this.equipmentReportingCodeDetailComponent.setType(isNewEquipmentReportingCode);
      this.equipmentReportingCodeDetailComponent.setVisibility(true);
    }
    this.showDetailPanel = true;
  }

  public addNewEquipmentReportingCode() {
    this.selectedEquipmentReportingCode = new EquipmentReportingCode();
    this.displayDetailPanel(true);
  }

  public hideDetailPanel() {
    this.showDetailPanel = false;
  }

  public submit(equipmentReportingCode: EquipmentReportingCode) {
    let found: boolean = false;
    const existingEquipmentReportingCode = this.equipmentReportingCodes.filter(c => (((c.code.toLowerCase() === equipmentReportingCode.code.toLowerCase())
      && (c.text.toLowerCase() === equipmentReportingCode.text.toLowerCase()))
      || (c.code.toLowerCase() === equipmentReportingCode.code.toLowerCase())));
    if (existingEquipmentReportingCode && existingEquipmentReportingCode.length) {
      const code = existingEquipmentReportingCode[0].code;
      const description = existingEquipmentReportingCode[0].text;
      const id = existingEquipmentReportingCode[0].id;
      if (code.toLowerCase() === equipmentReportingCode.code.toLowerCase() && description.toLowerCase() === equipmentReportingCode.text.toLowerCase()) {
        this.notificationService.errorMsgWithHtml('Equipment Readiness Code already exists.', 'Error');
        return false;
      } else if (code.toLowerCase() === equipmentReportingCode.code.toLowerCase()){
        if (id.toLowerCase() !== equipmentReportingCode.id.toLowerCase()) {
          equipmentReportingCode.id = id; }
        found = true;
      }
    }
    if (found){
      this.updateEquipmentReportingCode(equipmentReportingCode);
    }else{
      this.createEquipmentReportingCode(equipmentReportingCode);
    }
  }

  private updateEquipmentReportingCode(equipmentReportingCode: EquipmentReportingCode) {
    this.isLoading = true;
    const subscription = this.assemblageLookupApiService.updateEquipmentReportingCode(equipmentReportingCode)
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        this.handleUpdatedEquipmentReportingCode(equipmentReportingCode, result);
      });
    subscription.add(() => this.isLoading = false);
  }

  private createEquipmentReportingCode(equipmentReportingCode: EquipmentReportingCode) {
    this.isLoading = true;
    const subscription = this.assemblageLookupApiService.createEquipmentReportingCode(equipmentReportingCode)
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        this.handleUpdatedEquipmentReportingCode(equipmentReportingCode, result);
      });
    subscription.add(() => this.isLoading = false);
  }

  private handleUpdatedEquipmentReportingCode(equipmentReportingCode: EquipmentReportingCode, newEquipmentReportingCodes: EquipmentReportingCode[]) {
    this.equipmentReportingCodes = newEquipmentReportingCodes;
    this.populateDataWrapper();
    const equipmentReporting = this.equipmentReportingCodes.filter(f => f.code === equipmentReportingCode.code
      && f.text === equipmentReportingCode.text)[0] as EquipmentReportingCode;
    if (equipmentReporting) {
      this.showDetails(equipmentReporting);
    }
  }

  public delete(equipmentReportingCode: EquipmentReportingCode) {
    this.isLoading = true;
    const subscription = this.assemblageLookupApiService.deleteEquipmentReportingCode(equipmentReportingCode)
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoading = false))
      .subscribe((result) => {
        this.equipmentReportingCodes = result;
        this.populateDataWrapper();
        this.hideDetailPanel();
        if (this.equipmentReportingCodeDetailComponent) {
          this.equipmentReportingCodeDetailComponent.setVisibility(false);
        }
      });
    subscription.add(() => this.isLoading = false);
  }
}
