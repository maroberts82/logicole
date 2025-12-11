import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {ConsultantComponent} from './consultant.component';
import {CommonComponentsModule} from '@lc-common-components';
import {DirectivesModule} from '../../../directives/directives.module';
import {FormsModule} from '@angular/forms';
import {PaginationModule} from 'ngx-bootstrap/pagination';
import {PipesModule} from '../../../pipes/pipes.module';
import {TooltipModule} from 'ngx-bootstrap/tooltip';
import {ConsultantManagementComponent} from './consultant-management/consultant-management.component';
import {AssetApiService} from '../asset-management/services/asset-api.service';
import {AssetService} from '../asset-management/services/asset.service';
import {ConsultantApiService} from './services/consultant-api.service';
import {ConsultantService} from './services/consultant.service';
import {ConsultantRoutingModule} from './consultant-routing.module';
import {ConsultantPaginationService} from './services/consultant-pagination.service';
import {NewConsultantComponent} from './views/new-consultant/new-consultant.component';
import {ConsultantMainCardComponent} from './components/consultant-main-card/consultant-main-card.component';
import {ConsultantEditComponent} from './components/consultant-main-card/consultant-edit/consultant-edit.component';
import {ConsultantViewComponent} from './components/consultant-main-card/consultant-view/consultant-view.component';
import {ConsultantDetailsComponent} from './views/consultant-details/consultant-details.component';

@NgModule({
  declarations: [
    ConsultantComponent,
    ConsultantManagementComponent,
    NewConsultantComponent,
    ConsultantDetailsComponent,
    ConsultantMainCardComponent,
    ConsultantViewComponent,
    ConsultantEditComponent
  ],
  imports: [
    CommonComponentsModule.forRoot(),
    CommonModule,
    ConsultantRoutingModule,
    DirectivesModule,
    FormsModule,
    PaginationModule.forRoot(),
    PipesModule.forRoot(),
    TooltipModule.forRoot()
  ],
  providers: [
    AssetApiService,
    AssetService,
    ConsultantApiService,
    ConsultantPaginationService,
    ConsultantService
  ]
})
export class ConsultantModule { }
