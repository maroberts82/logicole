import {Component, Input, OnChanges, OnDestroy, OnInit, SimpleChanges, ViewChild} from '@angular/core';
import {EMPTY, Subject} from 'rxjs';
import {Project} from '../../../models/project.model';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {ProjectService} from '../../../../services/project.service';
import {switchMap, takeUntil, tap} from 'rxjs/operators';
import {SectionSummary} from '../../../../section/models/section-summary.model';
import {UtilService} from '../../../../../../services/util.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../../services/permission.service';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';

@Component({
  selector: 'lc-project-associated-sections',
  templateUrl: './project-associated-sections.component.html'
})
export class ProjectAssociatedSectionsComponent implements OnInit, OnDestroy, OnChanges {
  @Input() public project: Project;

  public collapsed: boolean = false;
  public loadingSections: boolean = false;
  public canViewSections: string = ElementConstants.REAL_PROPERTY_SECTION_VIEW;
  public sectionSummaries: SectionSummary[] = [];

  private projectUpdated$: Subject<boolean> = new Subject<boolean>();
  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild('projectSectionsTableWrapper') public projectSectionsTableWrapper: LcDataWrapperComponent;
  public projectSectionsTableWrapperSettings: LcDataWrapperSettings = {
    id: 'projectSectionsTableWrapper',
    title: '',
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
    showRefresh: true,
    showExport: true,
    paginationSettings: {
      itemsPerPage: 10
    },
    isInnerObject: true
  };
  public projectSectionsPagingSelections: number[] = [5, 10, 25, 50, 75, 100];

  constructor(public projectService: ProjectService,
              public permissionService: PermissionService,
              public navigationService: StateNavigationService,
              public utilService: UtilService) { }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && changes.project && !changes.project.firstChange) {
      this.projectUpdated$.next(true);
    }
  }

  public ngOnInit() {
    if (this.permissionService.checkElements(this.canViewSections)) {
      this.populateSectionList();
      this.projectUpdated$.next(true);
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public trackById(index, section: SectionSummary): string {
    return section.id;
  }

  public availableSectionsAllDataUpdated(data: any): void {
    this.sectionSummaries = data.length ? data : [];
  }

  public availableSectionsDataUpdated(data: any): void {
    this.sectionSummaries = data.length ? data : [];
  }

  public populateSectionList(): void {
    this.projectUpdated$
      .pipe(
        switchMap(() => {
          this.sectionSummaries = [];
          if (!this.utilService.isNullOrEmpty(this.project.requirementRefList)) {
            const requirementIds: string[] = [];
            this.project.requirementRefList.forEach(requirementRef => {
              requirementIds.push(requirementRef.id);
            });
            if (requirementIds.length > 0) {
              return this.projectService.getSectionSummariesByRequirementIds(requirementIds);
            }
          }
          return EMPTY;
        }),
        takeUntil(this.destroy$),
        tap(() => {
          this.loadingSections = false;
        })
      )
      .subscribe(sections => {
        this.sectionSummaries = this.utilService.sortByName(sections, 'sectionName');
        for (let i = 0; i < this.sectionSummaries.length; i++) {
          this.sectionSummaries[i].isRecordActiveFormatted = this.utilService.getActiveFormatted(this.sectionSummaries[i].isRecordActive);
        }
        this.projectSectionsTableWrapper.populateDataList(this.sectionSummaries);
      });
  }

  public onRequirementSummaryClick(sectionSummary: SectionSummary): void {
    if (sectionSummary !== null) {
      this.navigationService.navigateToStateWithDataParameters(RouteConstants.REAL_PROPERTY_SECTION_VIEW, {'id': sectionSummary.id});
    }
  }
}
