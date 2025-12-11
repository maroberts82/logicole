import {Component, ElementRef, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcSearchFiltersComponent} from '@lc-common-components';
import {SectionService} from '../../../../services/section.service';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {UtilService} from '../../../../../../services/util.service';
import {ElementConstants} from '@lc-constants/*';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {ProjectSummary} from '../../../../project/models/project-summary.model';
import {PermissionService} from '../../../../../../services/permission.service';
import {ProjectTypeRef} from '../../../../project/models/project-type-ref.model';
import {ProjectCodeRef} from '../../../../project/models/project-code-ref.model';
import {ProjectMilestone} from '../../../../project/models/project-milestone.model';

@Component({
  selector: 'lc-section-projects',
  templateUrl: './section-projects.component.html',
  styles: []
})

export class SectionProjectsComponent implements OnInit, OnDestroy {
  public sectionProjectSummaries: ProjectSummary[] = [];
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public collapsed: boolean = false;
  public canViewSelectedProjects: boolean = false;
  public isLoadingProjects: boolean = false;

  @ViewChild('projectsDataWrapper')
  public projectsDataWrapper: LcDataWrapperComponent;
  public projectsDataWrapperSettings: LcDataWrapperSettings = {
    id: 'projectsDataWrapper',
    title: 'Related Projects',
    isInnerObject: false,
    dataFields: [
      {label: 'Project Number', name: 'projectNumber', sortable: true, filterable: true, exportable: true},
      {label: 'Project Title', name: 'projectTitle', sortable: true, filterable: true, exportable: true},
      {label: 'Project Type', name: 'projectType', sortable: true, filterable: true, exportable: true},
      {label: 'Project Code', name: 'projectCode', sortable: true, filterable: true, exportable: true},
      {label: 'Site Name', name: 'siteName', sortable: true, filterable: true, exportable: true},
      {label: 'Design Fiscal Year', name: 'designFiscalYear', sortable: true, filterable: true, exportable: true},
      {label: 'Construction Fiscal Year', name: 'constructionFiscalYear', sortable: true, filterable: true, exportable: true},
      {label: 'Last Completed Milestone', name: 'lastCompletedMilestoneCode', sortable: true, filterable: true, exportable: true}
    ],
    filterSettings: {
      placeholder: "Filter Projects",
      ariaLabel: "Filter Projects"
    },
    exportSettings: {
      generateHeaders: true,
      fileName: 'sectionProjects',
      exportAsExcelCsv: false
    },
    isCollapsible: true,
    showRefresh: true,
    paginationSettings: {
      itemsPerPage: 25
    }
  };

  @ViewChild('projectsTable', {static: true})
  public projectsTable: ElementRef<HTMLTableElement>;

  @ViewChild(LcSearchFiltersComponent, {static: true})
  public searchFiltersComponent: LcSearchFiltersComponent;

  constructor(private navigationService: StateNavigationService,
              private permissionService: PermissionService,
              public sectionService: SectionService,
              public utilService: UtilService){
  }

  public ngOnInit() {
    this.canViewProjectDetails();
    this.loadSectionProjects();
    this.subscribeToProjectsAfterUpdate();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public canViewProjectDetails() {
    this.canViewSelectedProjects = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_PROJECT_VIEW);
  }
  public subscribeToProjectsAfterUpdate() {
    this.utilService.subscribeToRefresh(this.destroy$,
    this.sectionService.refreshProjectsList$,
    this.populateProjects.bind(this));
  }

  public loadSectionProjects() {
    this.populateProjects();
  }

  public populateProjects(): void {
    this.sectionProjectSummaries = [];
    this.isLoadingProjects = true;
    this.sectionService.getProjectsBySectionId(this.sectionService.selectedSection.id)
       .pipe(takeUntil(this.destroy$))
       .subscribe( summaries => {
         for ( let i: number = 0; summaries != null && i < summaries.length; i++ ) {
           const projectSummary: ProjectSummary = new ProjectSummary();
           projectSummary.id = summaries[i].id;
           if (!this.utilService.isNullOrUndefined(summaries[i].siteRef)) {
             projectSummary.siteName = summaries[i].siteRef.name;
           }
           projectSummary.projectNumber = summaries[i].projectNumber;
           projectSummary.projectTitle = summaries[i].title;
           if (!this.utilService.isNullOrUndefined(summaries[i].projectClassification.typeRefList)) {
             projectSummary.projectType = this.getAllProjectTypes(summaries[i].projectClassification.typeRefList);
           }
           if (!this.utilService.isNullOrUndefined(summaries[i].projectClassification.codeRefList)) {
             projectSummary.projectCode = this.getAllProjectCodes(summaries[i].projectClassification.codeRefList);
           }
           projectSummary.designFiscalYear = summaries[i].projectClassification.designFiscalYear;
           projectSummary.constructionFiscalYear = summaries[i].projectClassification.workFiscalYear;
           projectSummary.lastCompletedMilestoneCode = this.getLastCompletedMilestone(summaries[i].milestoneList);

           const filtered = this.sectionProjectSummaries.filter(obj => {
             return obj.id === projectSummary.id;
           });
           if (filtered.length === 0) {
             this.sectionProjectSummaries.push(projectSummary);
           }
         }
         if ( this.projectsDataWrapper ) {
           this.projectsDataWrapper.populateDataList(this.sectionProjectSummaries);
         }
         this.isLoadingProjects = false;
       });
  }

  public dataDisplayUpdated(allData: any[]): void {
    this.sectionProjectSummaries = allData || [];
  }

  public allDataUpdated(data: any[]): void {
  }

  public refreshButtonClicked(): void {
    this.populateProjects();
  }

  public selectProjectSummary(selectedProjectSummary: ProjectSummary): void {
    if (selectedProjectSummary != null) {
      this.sectionService.goToProject(selectedProjectSummary);
    }
  }

  private getAllProjectCodes(projectCodeList: ProjectCodeRef[]): string {
    let codes: string = '';
    for (let i: number = 0; i < projectCodeList.length; i++) {
        if ( i === projectCodeList.length - 1) {
          codes += projectCodeList[i].code;
        } else {
          codes += projectCodeList[i].code + ', ';
        }
    }

    return codes;

  }

  private getAllProjectTypes(projectTypeList: ProjectTypeRef[]): string {
    let types: string = '';
    for (let i: number = 0; i < projectTypeList.length; i++) {
      if ( i === projectTypeList.length - 1) {
         types += projectTypeList[i].type;
      } else {
         types += projectTypeList[i].type + ', ';
      }
    }

    return types;
  }

  private getLastCompletedMilestone(projectMilestone: ProjectMilestone[]): string {
    let milestoneCode: string = '';
    let lastMilestone: ProjectMilestone = new ProjectMilestone();

      for (let i: number = 0; projectMilestone != null && i < projectMilestone.length; i++) {
        const endDate1 = this.utilService.formatDateToCompare(new Date(lastMilestone.projectedCompletionDate));
        const endDate2 = this.utilService.formatDateToCompare(new Date(projectMilestone[i].projectedCompletionDate));
        if (projectMilestone[i].percentComplete === 100 && (this.utilService.isNullOrEmpty(lastMilestone) || (endDate1 < endDate2))) {
          lastMilestone = projectMilestone[i];
          milestoneCode = lastMilestone.milestoneRef.code;
        }
      }

    return milestoneCode;
  }

}

