import {Component, OnInit, ViewChild} from '@angular/core';
import {SectionProjectsComponent} from './section-projects/section-projects.component';
import {SectionRequirementsComponent} from './section-requirements/section-requirements.component';
import {SectionWorkOrdersComponent} from './section-work-orders/section-work-orders.component';
import {SectionSchedulesComponent} from './section-schedules/section-schedules.component';

@Component({
  selector: 'lc-section-related-records-tab-pane',
  templateUrl: './section-related-records-tab-pane.component.html',
  styles: []
})
export class SectionRelatedRecordsTabPaneComponent implements OnInit {

  @ViewChild('sectionProjectsComponent') public sectionProjectsComponent: SectionProjectsComponent;
  @ViewChild('sectionRequirementsComponent') public sectionRequirementsComponent: SectionRequirementsComponent;
  @ViewChild('sectionWorkOrdersComponent') public sectionWorkOrdersComponent: SectionWorkOrdersComponent;
  @ViewChild('sectionSchedulesComponent') public sectionSchedulesComponent: SectionSchedulesComponent;

  constructor() {
  }

  public ngOnInit() {
  }

  public refreshRelatedRecords() {
    if (this.sectionProjectsComponent) {
      this.sectionProjectsComponent.loadSectionProjects();
    }
    if (this.sectionRequirementsComponent) {
      this.sectionRequirementsComponent.loadSectionRequirements();
    }
    if (this.sectionWorkOrdersComponent) {
      this.sectionWorkOrdersComponent.loadSectionWorkOrders();
    }
    if (this.sectionSchedulesComponent) {
      this.sectionSchedulesComponent.loadSectionSchedules();
    }
  }
}
