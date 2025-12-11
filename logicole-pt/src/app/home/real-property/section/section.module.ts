import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';

import {SectionRoutingModule} from './section-routing.module';
import {SectionComponent} from './section.component';
import {SectionManagementComponent} from './views/section-management/section-management.component';
import {SectionDetailsComponent} from './views/section-details/section-details.component';
import {SectionNotesComponent} from './components/section-notes/section-notes.component';
import {SectionAttachmentsComponent} from './components/section-attachments/section-attachments.component';
import {SectionAssetsTabPaneComponent} from './components/section-assets-tab-pane/section-assets-tab-pane.component';
import {SectionAssetsComponent} from './components/section-assets-tab-pane/section-assets/section-assets.component';
import {SectionConditionTabPaneComponent} from './components/section-condition-tab-pane/section-condition-tab-pane.component';
import {SectionCoreTabPaneComponent} from './components/section-core-tab-pane/section-core-tab-pane.component';
import {SectionRelatedRecordsTabPaneComponent} from './components/section-related-records-tab-pane/section-related-records-tab-pane.component';
import {SectionSystemInformationComponent} from './components/section-core-tab-pane/section-system-information/section-system-information.component';
import {SectionAuditComponent} from './components/section-core-tab-pane/section-audit/section-audit.component';
import {SectionCommentsComponent} from './components/section-core-tab-pane/section-comments/section-comments.component';
import {SectionDataComponent} from './components/section-core-tab-pane/section-data/section-data.component';
import {SectionPaintInformationComponent} from './components/section-core-tab-pane/section-paint-information/section-paint-information.component';
import {SectionCurrentComponent} from './components/section-condition-tab-pane/section-current/section-current.component';
import {SectionHistoryComponent} from './components/section-condition-tab-pane/section-history/section-history.component';
import {RealPropertyComponentsModule} from '../components/real-property-components.module';
import {DirectivesModule} from '../../../directives/directives.module';
import {PipesModule} from '../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';
import {PaginationModule} from 'ngx-bootstrap/pagination';
import {TooltipModule} from 'ngx-bootstrap/tooltip';
import {UIRouterModule} from '@uirouter/angular';
import {SectionBulkUpdateConfirmComponent} from './components/section-bulk-update/section-bulk-update-confirm/section-bulk-update-confirm.component';
import {SectionBulkUpdateResultsComponent} from './components/section-bulk-update/section-bulk-update-results/section-bulk-update-results.component';
import {NewSectionComponent} from './views/new-section/new-section.component';
import {SectionProjectsComponent} from './components/section-related-records-tab-pane/section-projects/section-projects.component';
import {SectionRequirementsComponent} from './components/section-related-records-tab-pane/section-requirements/section-requirements.component';
import {SectionWorkOrdersComponent} from './components/section-related-records-tab-pane/section-work-orders/section-work-orders.component';
import {SectionAdditionalDetailsComponent} from './components/section-core-tab-pane/section-additional-details/section-additional-details.component';
import {SectionSchedulesComponent} from './components/section-related-records-tab-pane/section-schedules/section-schedules.component';
import {SectionReportsComponent} from './views/section-reports/section-reports.component';


@NgModule({
  declarations: [
    SectionComponent,
    SectionManagementComponent,
    SectionDetailsComponent,
    SectionNotesComponent,
    SectionAttachmentsComponent,
    SectionAssetsTabPaneComponent,
    SectionAssetsComponent,
    SectionConditionTabPaneComponent,
    SectionCoreTabPaneComponent,
    SectionRelatedRecordsTabPaneComponent,
    SectionSystemInformationComponent,
    SectionAuditComponent,
    SectionCommentsComponent,
    SectionDataComponent,
    SectionPaintInformationComponent,
    SectionCurrentComponent,
    SectionHistoryComponent,
    SectionManagementComponent,
    SectionDetailsComponent,
    SectionNotesComponent,
    SectionAttachmentsComponent,
    SectionAssetsTabPaneComponent,
    SectionAssetsComponent,
    SectionConditionTabPaneComponent,
    SectionCoreTabPaneComponent,
    SectionRelatedRecordsTabPaneComponent,
    SectionSystemInformationComponent,
    SectionAuditComponent,
    SectionCommentsComponent,
    SectionDataComponent,
    SectionPaintInformationComponent,
    SectionCurrentComponent,
    SectionHistoryComponent,
    SectionBulkUpdateConfirmComponent,
    SectionBulkUpdateResultsComponent,
    NewSectionComponent,
    SectionProjectsComponent,
    SectionRequirementsComponent,
    SectionWorkOrdersComponent,
    SectionAdditionalDetailsComponent,
    SectionSchedulesComponent,
    SectionReportsComponent

  ],
  imports: [
    CommonModule,
    SectionRoutingModule,
    RealPropertyComponentsModule,
    DirectivesModule,
    FormsModule,
    ReactiveFormsModule,
    PaginationModule.forRoot(),
    PipesModule.forRoot(),
    TooltipModule.forRoot(),
    UIRouterModule,
    CommonComponentsModule,
  ]
})
export class SectionModule {
}
