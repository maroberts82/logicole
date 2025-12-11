import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {CommonComponentsModule} from '@lc-common-components';
import {ViewsModule} from './views/views.module';

@NgModule({
  imports: [
    CommonModule,
    CommonComponentsModule,
    ViewsModule
  ],

  declarations: [
 ],
  exports: [
  ],
  providers: [
  ]
})
export class SystemNotificationModule { }
