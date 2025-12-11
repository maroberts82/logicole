import {Component, OnInit} from '@angular/core';
import {RouteConstants} from '@lc-constants/*';
import {StateNavigationService} from 'app/services/state-navigation.service';
import {InvAuditsService} from '../services/inv-audits.service';

@Component({
  selector: 'lc-inv-audit-cancelled-details',
  templateUrl: './inv-audit-cancelled-details.component.html',
  styles: []
})
export class InvAuditCancelledDetailsComponent implements OnInit {

  public cancelReason: string = '';
  public collapseScopeSection: boolean = false;

  constructor(private navigationService: StateNavigationService,
              public invAuditsService: InvAuditsService) {
  }

  public ngOnInit() {
  }

  public goBack() {
    this.navigationService.navigateTo(RouteConstants.INVENTORY_AUDIT);
  }
}
