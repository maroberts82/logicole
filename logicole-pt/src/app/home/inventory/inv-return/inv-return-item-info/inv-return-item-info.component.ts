import {Component, OnInit} from '@angular/core';
import {InvReturnService} from '../services/inv-return.service';
import {InvReturn} from '../models/inv-return.model';

@Component({
  selector: 'lc-inv-return-item-info',
  templateUrl: './inv-return-item-info.component.html',
  styles: []
})
export class InvReturnItemInfoComponent implements OnInit {

  public selectedReturn: InvReturn;

  public collapseReturnItemDetailsIsOpen: boolean = true;

  constructor(private invReturnService: InvReturnService) {
  }

  public ngOnInit() {
    this.selectedReturn = this.invReturnService.getSelectedReturn();
  }
}
