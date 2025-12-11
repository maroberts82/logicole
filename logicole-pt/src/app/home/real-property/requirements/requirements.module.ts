import {NgModule} from '@angular/core';
import {CommonModule, DecimalPipe} from '@angular/common';
import {RequirementsRoutingModule} from './requirements-routing.module';
import {RequirementsManagementComponent} from './views/requirements-management/requirements-management.component';
import {RequirementsDetailsComponent} from './views/requirements-details/requirements-details.component';
import {RequirementAdditionalDetailsComponent} from './components/requirement-additional-details/requirement-additional-details.component';
import {RequirementAnalysisComponent} from './components/requirement-analysis/requirement-analysis.component';
import {RequirementEstimateComponent} from './components/requirement-estimate/requirement-estimate.component';
import {RequirementAttachmentsComponent} from './components/requirement-attachments/requirement-attachments.component';
import {RequirementEquipmentComponent} from './components/requirement-equipment/requirement-equipment.component';
import {RequirementSpaceComponent} from './components/requirement-space/requirement-space.component';
import {RequirementPackageComponent} from './components/requirement-package/requirement-package.component';
import {NewRequirementComponent} from './views/new-requirement/new-requirement.component';
import {RequirementsMessageBoxControlsComponent} from './views/requirements-message-box-controls/requirements-message-box-controls.component';
import {RequirementsCumulativeEstimateComponent} from './views/requirements-cumulative-estimate/requirements-cumulative-estimate.component';
import {CommonComponentsModule} from '@lc-common-components';
import {DirectivesModule} from '../../../directives/directives.module';
import {PipesModule} from '../../../pipes/pipes.module';
import {PaginationModule} from 'ngx-bootstrap/pagination';
import {TooltipModule} from 'ngx-bootstrap/tooltip';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';
import {RequirementsComponent} from './requirements.component';
import {RealPropertyComponentsModule} from '../components/real-property-components.module';
import {RequirementSectionsComponent} from './components/requirement-sections/requirement-sections.component';
import {RequirementWorkflowComponent} from './components/requirement-workflow/requirement-workflow.component';
import {RequirementsHeaderComponent} from './views/requirements-header/requirements-header.component';
import {RequirementJournalsComponent} from './components/requirement-journals/requirement-journals.component';
import {RequirementBulkUpdateConfirmComponent} from './components/requirement-bulk-update/requirement-bulk-update-confirm/requirement-bulk-update-confirm.component';
import {RequirementBulkUpdateResultsComponent} from './components/requirement-bulk-update/requirement-bulk-update-results/requirement-bulk-update-results.component';
import {RequirementJournalActionInfoComponent} from './views/requirement-journal-action-info/requirement-journal-action-info.component';
import {RequirementsRequestActionInfoComponent} from './views/requirements-request-action-info/requirements-request-action-info.component';
import {RequirementsPrioritizationComponent} from './views/requirements-prioritization/requirements-prioritization.component';
import {DragDropModule} from '@angular/cdk/drag-drop';
import {RequirementsGraphicalSearchComponent} from './views/requirements-graphical-search/requirements-graphical-search.component';
import {RequirementLegacyWorkflowComponent} from './components/requirement-legacy-workflow/requirement-legacy-workflow.component';
import {RequirementsFormGenerationComponent} from './views/requirements-form-generation/requirements-form-generation.component';
import {DaForm4283Component} from './components/requirement-forms/da-form4283/da-form4283.component';
import {DdForm1391Component} from './components/requirement-forms/dd-form1391/dd-form1391.component';
import {RequirementBase} from './views/common/requirement.base';
import {RequirementFundingComponent} from './components/requirement-funding/requirement-funding.component';
import { RequirementFundingDetailsComponent } from './components/requirement-funding/requirement-funding-details/requirement-funding-details.component';

@NgModule({
  declarations: [
    RequirementBase,
    RequirementsManagementComponent,
    RequirementsDetailsComponent,
    RequirementAdditionalDetailsComponent,
    RequirementAnalysisComponent,
    RequirementEstimateComponent,
    RequirementAttachmentsComponent,
    RequirementEquipmentComponent,
    RequirementSectionsComponent,
    RequirementSpaceComponent,
    RequirementPackageComponent,
    RequirementWorkflowComponent,
    NewRequirementComponent,
    RequirementsMessageBoxControlsComponent,
    RequirementsCumulativeEstimateComponent,
    RequirementsComponent,
    RequirementsHeaderComponent,
    RequirementJournalsComponent,
    RequirementBulkUpdateConfirmComponent,
    RequirementBulkUpdateResultsComponent,
    RequirementJournalActionInfoComponent,
    RequirementsRequestActionInfoComponent,
    RequirementsPrioritizationComponent,
    RequirementsGraphicalSearchComponent,
    RequirementLegacyWorkflowComponent,
    RequirementsFormGenerationComponent,
    DaForm4283Component,
    DdForm1391Component,
    RequirementFundingComponent,
    RequirementFundingDetailsComponent
  ],
    imports: [
        CommonModule,
        RequirementsRoutingModule,
        CommonComponentsModule.forRoot(),
        DirectivesModule,
        FormsModule,
        ReactiveFormsModule,
        PaginationModule.forRoot(),
        PipesModule.forRoot(),
        TooltipModule.forRoot(),
        RealPropertyComponentsModule,
        DragDropModule
    ],
  providers: [
    DecimalPipe,
  ],
  entryComponents: [
    RequirementsComponent
  ],
})
export class RequirementsModule {
}
