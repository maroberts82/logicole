import {Component, OnInit} from '@angular/core';
import {InvReturnService} from '../services/inv-return.service';
import {InvReturn} from '../models/inv-return.model';

@Component({
  selector: 'lc-inv-return-history',
  templateUrl: './inv-return-history.component.html',
  styles: []
})
export class InvReturnHistoryComponent implements OnInit {

  public collapseReturnHistoryEvent: boolean = false;

  constructor(public invReturnService: InvReturnService) {
  }

  public ngOnInit() {
  }
}
