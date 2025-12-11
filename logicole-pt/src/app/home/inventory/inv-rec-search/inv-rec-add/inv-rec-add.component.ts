import {Component, OnInit} from '@angular/core';
import {RouteConstants} from '@lc-constants/*';
import {StateNavigationService} from 'app/services/state-navigation.service';

@Component({
  selector: 'lc-inv-rec-add',
  templateUrl: 'inv-rec-add.component.html'
})
export class InvRecAddComponent implements OnInit {

  constructor(private navigationService: StateNavigationService) {
  }

  public ngOnInit() {
  }

  public goToInventoryRecordSearch(): void {
    this.navigationService.navigateTo(RouteConstants.INVENTORY_REC_SEARCH);
  }
}
