import { Component, OnInit } from '@angular/core';
import {EhrItemSyncService} from '../../services/ehr-item-sync.service';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';

@Component({
  selector: 'lc-ehr-abi-search-details',
  templateUrl: './ehr-abi-search-details.component.html',
  styleUrls: []
})
export class EhrAbiSearchDetailsComponent implements OnInit {

  public viewNewOffer: boolean = false;

  constructor(public ehrItemSyncService: EhrItemSyncService,
              private navigationService: StateNavigationService) { }

  public ngOnInit() {
    this.viewNewOffer = false;
  }

  public createItem(): void {
    this.viewNewOffer = true;
  }

  public cancelCreateItem(): void {
    this.viewNewOffer = false;
  }

  public goBack() {
    this.navigationService.back();
  }
}
