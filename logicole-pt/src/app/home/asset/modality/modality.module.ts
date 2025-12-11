import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {ModalityComponent} from './modality.component';
import {ModalityRoutingModule} from './modality-routing.module';
import {CommonComponentsModule} from '@lc-common-components';
import {DirectivesModule} from '../../../directives/directives.module';
import {FormsModule} from '@angular/forms';
import {NgSelectModule} from '@ng-select/ng-select';
import {PaginationModule} from 'ngx-bootstrap/pagination';
import {PipesModule} from '../../../pipes/pipes.module';
import {TooltipModule} from 'ngx-bootstrap/tooltip';
import {ModalityService} from './services/modality.service';
import {ModalityApiService} from './services/modality-api.service';
import {ModalityManagementComponent} from './views/modality-management/modality-management.component';
import {ModalityPaginationService} from './services/modality-pagination.service';
import { ModalityEditComponent } from './components/modality-main-card/modality-edit/modality-edit.component';
import { NewModalityComponent } from './views/new-modality/new-modality.component';
import {AssetClassificationApiService} from '../classification/services/asset-classification-api.service';
import { ModalityMainCardComponent } from './components/modality-main-card/modality-main-card.component';
import { ModalityViewComponent } from './components/modality-main-card/modality-view/modality-view.component';
import { ModalityDetailsComponent } from './views/modality-details/modality-details.component';


@NgModule({
  declarations: [
    ModalityComponent,
    ModalityManagementComponent,
    ModalityEditComponent,
    NewModalityComponent,
    ModalityMainCardComponent,
    ModalityViewComponent,
    ModalityDetailsComponent
  ],
  imports: [
    CommonComponentsModule.forRoot(),
    CommonModule,
    DirectivesModule,
    FormsModule,
    ModalityRoutingModule,
    NgSelectModule,
    PaginationModule.forRoot(),
    PipesModule.forRoot(),
    TooltipModule.forRoot()
  ],
  providers: [
    ModalityApiService,
    ModalityPaginationService,
    ModalityService,
    AssetClassificationApiService
  ]
})
export class ModalityModule { }
