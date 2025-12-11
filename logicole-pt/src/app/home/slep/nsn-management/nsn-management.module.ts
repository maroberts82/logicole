import {NgModule} from '@angular/core';
import {CommonModule, DatePipe} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {CommonComponentsModule} from '@lc-common-components';
import {NsnManagementRouterModule} from './nsn-management-router.module';
import {NsnManagementComponent} from './nsn-management.component';
import {AddNsnComponent} from './add-nsn/add-nsn.component';
import {EditNsnComponent} from './edit-nsn/edit-nsn.component';
import {NsnManagementApiService} from './services/nsn-management-api.service';
import {NsnManagementStateService} from './services/nsn-management-state.service';
import {LcSlepNsnInputComponent} from '../components/lc-slep-nsn-input/lc-slep-nsn-input.component';

@NgModule({
  imports: [
    CommonComponentsModule.forRoot(),
    CommonModule,
    FormsModule,
    NsnManagementRouterModule
  ],
  declarations: [
    AddNsnComponent,
    EditNsnComponent,
    LcSlepNsnInputComponent,
    NsnManagementComponent
  ],
  exports: [
    AddNsnComponent,
    EditNsnComponent,
    LcSlepNsnInputComponent,
    NsnManagementComponent
  ],
  providers: [
    DatePipe,
    NsnManagementApiService,
    NsnManagementStateService
  ]
})
export class NsnManagementModule {
}
