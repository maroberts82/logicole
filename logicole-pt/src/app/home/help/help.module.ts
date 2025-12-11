import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {CommonComponentsModule} from '@lc-common-components';
import {DirectivesModule} from '../../directives/directives.module';
import {PaginationModule} from 'ngx-bootstrap/pagination';
import {TooltipModule} from 'ngx-bootstrap/tooltip';
import {PipesModule} from '../../pipes/pipes.module';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';
import {HelpComponent} from './help.component';
import {HelpCenterComponent} from './help-center/help-center.component';
import {HelpRoutingModule} from './help-routing.module';
import {HelpContextNavComponent} from './help-center/help-context-nav/help-context-nav.component';
import {HelpCenterContentComponent} from './help-center/help-center-content/help-center-content.component';
import {SXSComponent} from './help-center/sxs/sxs.component';
import {BpmnComponent} from './help-center/workflow/bpmn/bpmn.component';
import {PxPipe} from './help-center/px.pipe';
import {StepComponent} from './help-center/sxs/step/step.component';
import {StepContentComponent} from './help-center/sxs/step-content/step-content.component';
import {ZoomControlComponent} from './zoom-control/zoom-control.component';
import {WorkflowThumbnailComponent} from './workflow-thumbnail/workflow-thumbnail.component';
import {ViewPortComponent} from './view-port/view-port.component';
import {VpContentDirective} from './view-port/vp-content.directive';
import {HelpBuilderComponent} from './help-builder/help-builder.component';
import {ContextBuilderComponent} from './help-builder/context-builder/context-builder.component';
import {ContextMapComponent} from './help-builder/context-map/context-map.component';
import {HelpCenterTocComponent} from './help-center/help-center-toc/help-center-toc.component';
import {ContentUploadComponent} from './help-builder/content-upload/content-upload.component';
import {HtmlComponent} from './help-center/html/html.component';
import {SafeHtmlPipe} from './help-center/safe-html.pipe';
import {HelpFileComponent} from './help-builder/help-file/help-file.component';
import {TreeModule} from '@circlon/angular-tree-component';
import {StandAloneHelpComponent} from './help-center/stand-alone-help/stand-alone-help.component';
import {JkoContentComponent} from './help-center/jko-content/jko-content.component';
import {TocEditorComponent} from './toc-editor/toc-editor.component';
import {TocMapComponent} from './toc-editor/toc-map/toc-map.component';
import {NodeEditorComponent} from './toc-editor/node-editor/node-editor.component';
import {WorkflowComponent} from './help-center/workflow/workflow.component';
import {HelpCenterImportExportComponent} from './help-center-import-export/help-center-import-export.component';
import {VideoContentComponent} from './help-center/video-content/video-content.component';
import {RoleSelectorComponent} from './help-builder/role-selector/role-selector.component';
import {OrgSelectorComponent} from './help-builder/org-selector/org-selector.component';
import {HelpContentReportComponent} from './help-content-report/help-content-report.component';
import {HelpContextMapReportComponent} from './help-context-map-report/help-context-map-report.component';
import { PeContentComponent } from './help-center/pe-content/pe-content.component';
import { HelpTableComponent } from './help-center/help-table/help-table.component';
import { HelpLaunchComponent } from './help-center/help-launch/help-launch.component';
import { HelpCenterPackageUploadComponent } from './help-center-package-upload/help-center-package-upload.component';
import { AssetEditorComponent } from './help-builder/asset-editor/asset-editor.component';
import { ReleaseEditorComponent } from './help-builder/release-editor/release-editor.component';
import { AssetFormatEditorComponent } from './help-builder/asset-format-editor/asset-format-editor.component';
import { AssetFieldEditorComponent } from './help-builder/asset-field-editor/asset-field-editor.component';
import { AssetHistoryComponent } from './help-builder/asset-history/asset-history.component';
import { AssetHistoryElementComponent } from './help-builder/asset-history-element/asset-history-element.component';
import { AssetHistoryCellComponent } from './help-builder/asset-history-cell/asset-history-cell.component';
import { AssetListComponent } from './help-builder/asset-list/asset-list.component';
import { AssetFormatListComponent } from './help-builder/asset-format-list/asset-format-list.component';
import { CrosswalkComponent } from './help-center/crosswalk/crosswalk.component';
import { XwImageComponent } from './help-center/crosswalk/xw-image/xw-image.component';
import { XwFeatureDetailComponent } from './help-center/crosswalk/xw-feature-detail/xw-feature-detail.component';
import { XwFeatureListComponent } from './help-center/crosswalk/xw-feature-list/xw-feature-list.component';

@NgModule({
  imports: [
    CommonModule,
    CommonComponentsModule.forRoot(),
    HelpRoutingModule,
    ReactiveFormsModule,
    DirectivesModule,
    FormsModule,
    TreeModule,
    PaginationModule.forRoot(),
    PipesModule.forRoot(),
    TooltipModule.forRoot(),
  ],
  declarations: [
    HelpComponent,
    HelpCenterComponent,
    HelpBuilderComponent,
    HelpContextNavComponent,
    HelpCenterContentComponent,
    SXSComponent,
    WorkflowComponent,
    BpmnComponent,
    PxPipe,
    StepComponent,
    StepContentComponent,
    ZoomControlComponent,
    WorkflowThumbnailComponent,
    ViewPortComponent,
    VpContentDirective,
    ContextBuilderComponent,
    ContextMapComponent,
    HelpCenterTocComponent,
    ContentUploadComponent,
    HtmlComponent,
    SafeHtmlPipe,
    HelpFileComponent,
    StandAloneHelpComponent,
    JkoContentComponent,
    TocEditorComponent,
    TocMapComponent,
    NodeEditorComponent,
    HelpCenterImportExportComponent,
    VideoContentComponent,
    RoleSelectorComponent,
    OrgSelectorComponent,
    HelpContentReportComponent,
    HelpContextMapReportComponent,
    PeContentComponent,
    HelpTableComponent,
    HelpLaunchComponent,
    HelpCenterPackageUploadComponent,
    AssetEditorComponent,
    ReleaseEditorComponent,
    AssetFormatEditorComponent,
    AssetFieldEditorComponent,
    AssetHistoryComponent,
    AssetHistoryElementComponent,
    AssetHistoryCellComponent,
    AssetListComponent,
    AssetFormatListComponent,
    CrosswalkComponent,
    XwImageComponent,
    XwFeatureDetailComponent,
    XwFeatureListComponent,
  ],
  exports: [
    HelpCenterComponent
  ],
  entryComponents: [
    StepContentComponent
  ],
})
export class HelpModule {
}
