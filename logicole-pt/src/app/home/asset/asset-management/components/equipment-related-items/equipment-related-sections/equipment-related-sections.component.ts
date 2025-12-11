import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {SectionSummary} from '../../../../../real-property/section/models/section-summary.model';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {Section} from '../../../../../real-property/section/models/section.model';
import {AssetService} from '../../../services/asset.service';
import {UtilService} from '../../../../../../services/util.service';
import {RequirementsService} from '../../../../../real-property/services/requirements.service';
import {AssetApiService} from '../../../services/asset-api.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../../services/permission.service';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';

@Component({
  selector: 'lc-equipment-related-sections',
  templateUrl: './equipment-related-sections.component.html',
  styleUrls: []
})
export class EquipmentRelatedSectionsComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public loadingSections: boolean = false;
  public canViewSections: boolean = false;

  public sections: SectionSummary[] = [];
  public sectionList: SectionSummary[] = [];

  @ViewChild('sectionsDataWrapper')
  public sectionsDataWrapper: LcDataWrapperComponent;
  public sectionsDataWrapperSettings: LcDataWrapperSettings = {
    id: 'sectionsDataWrapper',
    title: 'Sections',
    isInnerObject: true,
    isCollapsible: true,
    dataFields: [
      {name: 'sectionName', label: 'Section Name', sortable: true, filterable: true, exportable: true},
      {name: 'installYear', label: 'Install Year', sortable: true, filterable: true, exportable: true},
      {name: 'facilityRef.name', label: 'Facility', sortable: true, filterable: true, exportable: true},
      {name: 'systemRef.description', label: 'Facility System', sortable: true, filterable: true, exportable: true},
      {name: 'subsystemRef.description', label: 'Facility Subsystem', sortable: true, filterable: true, exportable: true},
      {name: 'assemblyCategoryRef.description', label: 'Assembly Category', sortable: true, filterable: true, exportable: true},
      {name: 'componentSubtypeRef.description', label: 'Component Subtype', sortable: true, filterable: true, exportable: true},
      {name: 'isRecordActiveFormatted', label: 'Record Status', sortable: true, filterable: true, exportable: true}
    ],
    exportSettings: {
      columns: [
        {header: 'Section Name', fieldName: 'sectionName'},
        {header: 'Install Year', fieldName: 'installYear'},
        {header: 'Facility', fieldName: 'facilityRef.name'},
        {header: 'Facility System', fieldName: 'systemRef.description'},
        {header: 'Facility Subsystem', fieldName: 'subsystemRef.description'},
        {header: 'Assembly Category', fieldName: 'assemblyCategoryRef.description'},
        {header: 'Component Subtype', fieldName: 'componentSubtypeRef.description'},
        {header: 'Record Status', fieldName: 'isRecordActiveFormatted'}
      ],
      generateHeaders: true,
      fileName: 'Sections',
      exportAsExcelCsv: true
    },
    showRefresh: true,
    paginationSettings: {
      itemsPerPage: 10
    }
  };

  constructor(private permissionService: PermissionService,
              private stateNavigationService: StateNavigationService,
              private utilService: UtilService,
              public assetApiService: AssetApiService,
              public assetService: AssetService,
              public requirementsService: RequirementsService) { }

  public ngOnInit() {
    this.canViewSectionDetails();
    this.onPopulateSectionList();
    this.utilService.subscribeToRefresh(this.destroy$,
      this.assetService.refreshRelatedSections$,
      this.onPopulateSectionList.bind(this));
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public canViewSectionDetails() {
    this.canViewSections = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_REQUIREMENTS_VIEW);
  }

  public dataDisplayUpdated(allData: any[]): void {
    this.sections = allData || [];
  }

  public onPopulateSectionList(): void {
    this.loadingSections = true;
    const equipmentIds: string[] = [];
    equipmentIds.push(this.assetService.selectedAsset.id);
    this.assetApiService.getSectionsByEquipmentIds(equipmentIds)
      .pipe(takeUntil(this.destroy$), finalize(() => {
        this.loadingSections = false; }))
      .subscribe(sections => {
        this.sectionList = [];
        for (let i: number = 0; i < sections.length; i++) {
          const section: Section = sections[i];
          const sectionSummary = new SectionSummary();
          sectionSummary.id = section.id;
          sectionSummary.sectionName = section.sectionName;
          sectionSummary.isRecordActive = section.isRecordActive;
          sectionSummary.installYear = section.installYear;
          sectionSummary.facilityRef = section.facilityRef;
          sectionSummary.systemRef = section.systemRef;
          sectionSummary.subsystemRef = section.subsystemRef;
          sectionSummary.assemblyCategoryRef = section.assemblyCategoryRef;
          sectionSummary.componentSubtypeRef = section.componentSubtypeRef;
          sectionSummary.isRecordActiveFormatted = this.utilService.getActiveFormatted(section.isRecordActive);
          this.sectionList.push(sectionSummary);
        }
        this.sectionList = this.utilService.sortByName(this.sectionList, 'sectionName');
        if (this.sectionsDataWrapper) {
          this.sectionsDataWrapper.populateDataList(this.sectionList);
        }
    });
  }

  public selectSectionSummary(sectionSummary: SectionSummary): void {
    this.stateNavigationService.navigateToStateWithDataParameters(
      RouteConstants.REAL_PROPERTY_SECTION_VIEW, {'id': sectionSummary.id});
  }
}
