import {NgModule} from '@angular/core';
import {CommonModule, DatePipe, DecimalPipe} from '@angular/common';

import {ProjectRoutingModule} from './project-routing.module';
import {ProjectComponent} from './project.component';
import {NewProjectComponent} from './views/new-project/new-project.component';
import {ProjectAdditionalDetailsComponent} from './components/project-additional-details/project-additional-details.component';
import {ProjectEquipmentComponent} from './components/project-equipment/project-equipment.component';
import {ProjectSpaceComponent} from './components/project-space/project-space.component';
import {ProjectEstimateComponent} from './components/project-estimate/project-estimate.component';
import {ProjectAssignComponent} from './components/project-assign/project-assign.component';
import {ProjectAssignmentComponent} from './components/project-assign/project-assignment/project-assignment.component';
import {ProjectImpactListComponent} from './components/project-impacts/project-impact-list/project-impact-list.component';
import {ProjectMilestoneComponent} from './components/project-milestone/project-milestone.component';
import {ProjectAttachmentsComponent} from './components/project-attachments/project-attachments.component';
import {ProjectAssociatedRecordsComponent} from './components/project-associated-records/project-associated-records.component';
import {ProjectAssociatedRequirementsComponent} from './components/project-associated-records/project-associated-requirements/project-associated-requirements.component';
import {ProjectAssociatedProjectsComponent} from './components/project-associated-records/project-associated-projects/project-associated-projects.component';
import {ProjectEnvironmentalImpactsComponent} from './components/project-impacts/project-environmental-impacts/project-environmental-impacts.component';
import {ProjectManagementComponent} from './views/project-management/project-management.component';
import {ProjectDetailsComponent} from './views/project-details/project-details.component';
import {ProjectEstimateDetailsComponent} from './components/project-estimate/project-estimate-details/project-estimate-details.component';
import {ProjectDonatedResourcesComponent} from './components/project-estimate/project-donated-resources/project-donated-resources.component';
import {ProjectAssociatedWorkOrdersComponent} from './components/project-associated-records/project-associated-work-orders/project-associated-work-orders.component';
import {ProjectContractComponent} from './components/project-contract/project-contract.component';
import {ProjectDesignContractComponent} from './components/project-contract/project-design-contract/project-design-contract.component';
import {ProjectConstructionContractComponent} from './components/project-contract/project-construction-contract/project-construction-contract.component';
import {UIRouterModule} from '@uirouter/angular';
import {DirectivesModule} from '../../../directives/directives.module';
import {PipesModule} from '../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';
import {PaginationModule} from 'ngx-bootstrap/pagination';
import {TooltipModule} from 'ngx-bootstrap/tooltip';
import {RealPropertyComponentsModule} from '../components/real-property-components.module';
import {ProjectChecklistComponent} from './components/project-assign/project-checklist/project-checklist.component';
import {ProjectContactsComponent} from './components/project-contacts/project-contacts.component';
import {ProjectJournalsComponent} from './components/project-journals/project-journals.component';
import {ProjectAssociatedSectionsComponent} from './components/project-associated-records/project-associated-sections/project-associated-sections.component';
import {ProjectBulkUpdateConfirmComponent} from './views/project-bulk-update/project-bulk-update-confirm/project-bulk-update-confirm.component';
import {ProjectBulkUpdateResultsComponent} from './views/project-bulk-update/project-bulk-update-results/project-bulk-update-results.component';
import {ProjectJournalActionInfoComponent} from './views/project-journal-action-info/project-journal-action-info.component';
import {ProjectMilestoneDueInfoComponent} from './views/project-milestone-due-info/project-milestone-due-info.component';
import {ProjectImpactDetailsComponent} from './components/project-impacts/project-impact/project-impact-details/project-impact-details.component';
import {ProjectImpactZonesComponent} from './components/project-impacts/project-impact/project-impact-zones/project-impact-zones.component';
import {ProjectImpactComponent} from './components/project-impacts/project-impact/project-impact.component';
import {ProjectImpactsComponent} from './components/project-impacts/project-impacts.component';
import {ProjectImpactOccupantsComponent} from './components/project-impacts/project-impact/project-impact-occupants/project-impact-occupants.component';
import {ProjectWorkflowComponent} from './components/project-workflow/project-workflow.component';
import {ProjectChangeOrderComponent} from './components/project-contract/project-change-order/project-change-order.component';
import {ProjectGraphicalSearchComponent} from './views/project-graphical-search/project-graphical-search.component';
import {ProjectFundingComponent} from './components/project-funding/project-funding.component';
import {ProjectContractFundingComponent} from './components/project-contract/project-contract-funding/project-contract-funding.component';
import {ProjectFundingSummaryComponent} from './components/project-funding/project-funding-summary/project-funding-summary.component';
import {ProjectConstructionFundingDetailComponent} from './components/project-funding/project-construction-funding-detail/project-construction-funding-detail.component';
import { ProjectFundingDetailsComponent } from './components/project-funding/project-funding-details/project-funding-details.component';

@NgModule({
  declarations: [
    ProjectComponent,
    NewProjectComponent,
    ProjectAdditionalDetailsComponent,
    ProjectEquipmentComponent,
    ProjectSpaceComponent,
    ProjectEstimateComponent,
    ProjectEnvironmentalImpactsComponent,
    ProjectAssignComponent,
    ProjectAssignmentComponent,
    ProjectImpactListComponent,
    ProjectMilestoneComponent,
    ProjectAttachmentsComponent,
    ProjectAssociatedRecordsComponent,
    ProjectAssociatedRequirementsComponent,
    ProjectAssociatedProjectsComponent,
    ProjectManagementComponent,
    ProjectDetailsComponent,
    ProjectEstimateDetailsComponent,
    ProjectDonatedResourcesComponent,
    ProjectAssociatedWorkOrdersComponent,
    ProjectContractComponent,
    ProjectDesignContractComponent,
    ProjectConstructionContractComponent,
    ProjectChecklistComponent,
    ProjectContactsComponent,
    ProjectJournalsComponent,
    ProjectAssociatedSectionsComponent,
    ProjectBulkUpdateConfirmComponent,
    ProjectBulkUpdateResultsComponent,
    ProjectJournalActionInfoComponent,
    ProjectMilestoneDueInfoComponent,
    ProjectImpactDetailsComponent,
    ProjectImpactZonesComponent,
    ProjectImpactComponent,
    ProjectImpactOccupantsComponent,
    ProjectImpactsComponent,
    ProjectWorkflowComponent,
    ProjectChangeOrderComponent,
    ProjectGraphicalSearchComponent,
    ProjectContractFundingComponent,
    ProjectFundingComponent,
    ProjectFundingSummaryComponent,
    ProjectConstructionFundingDetailComponent,
    ProjectFundingDetailsComponent
  ],
  imports: [
    CommonModule,
    ProjectRoutingModule,
    DirectivesModule,
    FormsModule,
    ReactiveFormsModule,
    PaginationModule.forRoot(),
    PipesModule.forRoot(),
    TooltipModule.forRoot(),
    UIRouterModule,
    CommonComponentsModule,
    RealPropertyComponentsModule

  ],
  providers: [
    DatePipe,
    DecimalPipe,
  ],
  entryComponents: [
    ProjectComponent
  ]
})
export class ProjectModule {
}
