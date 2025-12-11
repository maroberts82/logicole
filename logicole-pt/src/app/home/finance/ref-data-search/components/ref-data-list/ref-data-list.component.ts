import {Component, OnInit, ViewChild} from '@angular/core';
import {RefDataService} from '../../../services/ref-data.service';
import {Subject} from 'rxjs';
import {DataField, LcDataWrapperComponent, LcDataWrapperSettings, LcSortByField} from '@lc-common-components';
import {RefData} from '../../../models/ref-data.model';
import {ColumnDefs} from '../../../models/column-defs.model';
import {concatMap, filter, finalize, map, take, takeUntil, tap} from 'rxjs/operators';
import {FilterField} from '../../../../../common-components/lc-data-wrapper/model/filter-field';
import {Transition} from '@uirouter/core';
import {ColumnType} from '../../../enums/column-type.enum';
import {NgForm} from '@angular/forms';
import {NotificationService} from '../../../../../services/core';
import {UtilService} from '../../../../../services/util.service';
import {ElementConstants} from '@lc-constants/*';

@Component({
  selector: 'lc-ref-data-list',
  templateUrl: './ref-data-list.component.html',
  styleUrls: ['./ref-data-list.component.scss']
})
export class RefDataListComponent implements OnInit {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public canEditRefData: string = ElementConstants.FINANCE_REFERENCE_DATA_EDIT;

  @ViewChild('addReferenceDataForm')
  public addReferenceDataForm: NgForm;

  @ViewChild(LcDataWrapperComponent)
  public referenceDataWrapper: LcDataWrapperComponent;

  public referenceDataSettings: LcDataWrapperSettings;
  public columnDefs: ColumnDefs[] = [];
  public referenceDisplayDataList: [] = [];
  public refData: RefData;
  public newLookupData: any = null;
  public loadingData: boolean = false;
  public isEditingRow: boolean = false;
  public isDeletingRow: boolean = false;

  public title: string;
  public collectionName: string;
  public defaultSortField: string;

  // Enum used in template
  public ColumnType = ColumnType;
  constructor(private refDataService: RefDataService,
              private transition: Transition,
              private notificationService: NotificationService,
              private utilService: UtilService) {}

  public ngOnInit() {
    this.loadTransitionParams();
    this.setReferenceDataSettings();
    this.loadReferenceData();
  }

  private loadTransitionParams() {
    const transitionParams = this.transition.params();
    if (transitionParams) {
      if (transitionParams.collectionName) {
        this.collectionName = transitionParams.collectionName;
      }
      if (transitionParams.title) {
        this.title = transitionParams.title;
      }
      if (transitionParams.defaultSortField) {
        this.defaultSortField = transitionParams.defaultSortField;
      }
    }
  }

  private setReferenceDataSettings() {
    this.referenceDataSettings = {
      id: 'referenceDataWrapper',
      title: this.title,
      filterSettings: {
        filterFields: this.getFilterFields()
      },
      dataFields: this.getDataFields(),
      sortSettings: {
        sortFields: this.getSortFields(),
        sortDirection: '',
        defaultSortField: this.defaultSortField
      },
      paginationSettings: {
        itemsPerPage: 25
      },
      showExport: true,
    };
  }

  private getFilterFields(): FilterField[] {
    const filterFields: FilterField[] = [];
    this.columnDefs.forEach(columnDef => {
      const filterField = columnDef.filterField ? columnDef.filterField : columnDef.field;
      filterFields.push({
        label: columnDef.headerName,
        name: filterField,
        selected: true,
      });
    });
    return filterFields;
  }

  private getDataFields(): DataField[] {
    const dataFields: DataField[] = [];
    this.columnDefs.forEach(columnDef => {
      dataFields.push({
        label: columnDef.headerName,
        name: columnDef.field,
        filterable: true,
        sortable: true,
      });
    });
    return dataFields;
  }

  private getSortFields(): LcSortByField[] {
    const sortFields: LcSortByField[] = [];
    this.columnDefs.forEach(columnDef => {
      sortFields.push({
        label: columnDef.headerName,
        name: columnDef.filterField || columnDef.field,
      });
    });
    return sortFields;
  }

  private loadReferenceData() {
    this.loadingData = true;
    this.refDataService.getRefDataListByCollectionName(this.collectionName)
      .pipe(
        // Make sure there are columnDefs
        filter(refDataList => !!(refDataList && refDataList.columnDefs)),
        tap(refData => {
          this.refData = refData;
          this.columnDefs = refData.columnDefs;
        }),
        concatMap(refData => this.refDataService.getRefDataDetail(refData.collectionName)),
        map(referenceDataList => referenceDataList.map(refDataDetail => {
          // Dynamically add isMarkedForEditing & isMarkedForDeleting properties, for PT only
          refDataDetail['isMarkedForEditing'] = false;
          refDataDetail['isMarkedForDeleting'] = false;
          return refDataDetail;
        })),
        finalize(() => this.loadingData = false),
        take(1),
      )
      .subscribe(referenceDataList => {
        this.referenceDataWrapper.populateDataList(referenceDataList);
        // Updated reference data settings with columnDefs and referenceData
        this.setReferenceDataSettings();
      });
  }

  public onSaveNewReferenceData(): void {
    if (this.addReferenceDataForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.addReferenceDataForm));
    } else {
      this.isEditingRow = false;
      this.refDataService.createReferenceData(this.collectionName, this.newLookupData)
        .pipe(takeUntil(this.destroy$))
        .subscribe(referenceData => {
          if (referenceData) {
            this.newLookupData = null;
            this.loadReferenceData();
          }
        });
    }
  }

  public onCancelNewSaveReferenceData(): void {
    this.newLookupData = null;
  }

  public onEditReferenceData(referenceData: any) {
    // when set to true, the other row actions are hidden, except this one.
    this.isEditingRow = true;
    referenceData.isMarkedForEditing = true;
  }

  public onDeleteReferenceData(referenceData: any) {
    this.isDeletingRow = true;
    referenceData.isMarkedForDeleting = true;
  }

  public onCancelDeleteReferenceData(referenceData: any) {
    this.isDeletingRow = false;
    referenceData.isMarkedForDeleting = false;
  }

  public onConfirmDeleteReferenceData(referenceData: any) {
    this.isDeletingRow = false;
    this.deleteReferenceData(referenceData);
  }

  private deleteReferenceData(referenceData: any) {
    this.refDataService.deleteReferenceData(this.collectionName, referenceData['id'])
      .pipe(
        take(1)
      )
      .subscribe(deleted => {
        if (deleted) {
          this.loadReferenceData();
        }
      });
  }

  public onSaveReferenceData(referenceData: any) {
    this.isEditingRow = false;
    referenceData.isMarkedForEditing = false;

    this.refDataService.updateReferenceData(this.collectionName, referenceData)
      .pipe(
        take(1)
      )
      .subscribe(updatedReferenceData => {
        if (updatedReferenceData) {
          this.loadReferenceData();
        }
      });
  }

  public onCancelSaveReferenceData(referenceData: any) {
    this.isEditingRow = false;
    referenceData.isMarkedForEditing = false;
  }

  public onDropdownValueChange(option: string) {
    // User selected "x" to clear values
    if (!option) {
      // TODO
    } else {
      // TODO
    }
  }
}
