import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import {IncomingItemSearchPipe} from './incoming-item-search.pipe';
import { PutAwayPipe } from './put-away.pipe';


@NgModule({
  imports: [
    CommonModule
  ],
  declarations: [
    IncomingItemSearchPipe,
    PutAwayPipe
  ],
  exports: [
    IncomingItemSearchPipe,
    PutAwayPipe
  ],
  providers: [

  ]
})
export class ReceivingPipesModule { }

