import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';
import {PaginationModule} from 'ngx-bootstrap/pagination';
import {TabsModule} from 'ngx-bootstrap/tabs';
import {PipesModule} from '../../../../pipes/pipes.module';
import {CreateNotificationComponent} from './create-notification/create-notification.component';
import {EditNotificationComponent} from './edit-notification/edit-notification.component';
import {CommonComponentsModule} from '@lc-common-components';

@NgModule({
  imports: [
    CommonModule,
    FormsModule,
    PaginationModule.forRoot(),
    TabsModule.forRoot(),
    PipesModule,
    ReactiveFormsModule,
    CommonComponentsModule.forRoot()
  ],
  declarations: [
    CreateNotificationComponent,
    EditNotificationComponent,
  ],

})
export class ViewsModule {
}
