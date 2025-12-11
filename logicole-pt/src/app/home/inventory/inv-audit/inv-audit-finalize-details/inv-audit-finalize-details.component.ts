import {Component, OnInit} from '@angular/core';
import {InvAuditsService} from '../services/inv-audits.service';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {RouteConstants} from '@lc-constants/*';
import {InvAuditCount} from '../models/inv-audit-count.model';
import {NotificationService} from '@lc-services/*';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';

@Component({
  selector: 'lc-inv-audit-finalize-details',
  templateUrl: './inv-audit-finalize-details.component.html',
  styles: []
})
export class InvAuditFinalizeDetailsComponent implements OnInit {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public countlist: InvAuditCount[] = [];
  public lowDollarCounts: InvAuditCount[] = [];
  public midDollarCounts: InvAuditCount[] = [];
  public highDollarCounts: InvAuditCount[] = [];

  public gainItems: InvAuditCount[] = [];
  public lossItems: InvAuditCount[] = [];
  public noChangeItems: InvAuditCount[] = [];

  public collapseLowItemsSection: boolean = false;
  public collapseMidItemsSection: boolean = false;
  public collapseHighItemsSection: boolean = false;

  public LOW_DOLLAR_THRESHOLD: number = 1000.00;
  public HIGH_DOLLAR_THRESHOLD: number = 5000.00;

  public viewNoChange: boolean = false;
  public viewGain: boolean = false;
  public viewLoss: boolean = false;

  public gettingFinalizeList:  boolean = false;

  constructor(public invAuditsService: InvAuditsService,
              private notificationService: NotificationService,
              private navigationService: StateNavigationService) {
  }

  public ngOnInit() {
    this.gettingFinalizeList = true;
    this.invAuditsService.getFinalizeListByAudit(this.invAuditsService.getSelectedAudit().id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(countlist => {
      for (let i = 0; i < countlist.length; i++) {
        if (countlist[i].adjustedQuantity < 0) {
          this.lossItems.push(countlist[i]);
        } else if (countlist[i].adjustedQuantity > 0) {
          this.gainItems.push(countlist[i]);
        } else {
          this.noChangeItems.push(countlist[i]);
        }
      }

      this.gettingFinalizeList = false;
    });

    this.goToNoChangeItems();
  }

  public goToGainItems() {
    this.countlist = this.gainItems;
    this.getDollarCounts();
    this.viewNoChange = false;
    this.viewGain = true;
    this.viewLoss = false;
  }

  public goToLossItems() {
    this.countlist = this.lossItems;
    this.getDollarCounts();
    this.viewNoChange = false;
    this.viewGain = false;
    this.viewLoss = true;
  }

  public goToNoChangeItems() {
    this.countlist = this.noChangeItems;
    this.viewNoChange = true;
    this.viewGain = false;
    this.viewLoss = false;
  }

  private getDollarCounts() {
    this.lowDollarCounts = [];
    this.midDollarCounts = [];
    this.highDollarCounts = [];

    for (let i = 0; i < this.countlist.length; i++) {
      if (Math.abs(this.countlist[i].adjustedValue) < this.LOW_DOLLAR_THRESHOLD) {
        this.lowDollarCounts.push(this.countlist[i]);
      } else if (Math.abs(this.countlist[i].adjustedValue) > this.HIGH_DOLLAR_THRESHOLD) {
        this.highDollarCounts.push(this.countlist[i]);
      } else {
        this.midDollarCounts.push(this.countlist[i]);
      }
    }
  }

  public goBack() {
    this.navigationService.navigateTo(RouteConstants.INVENTORY_AUDIT);
  }

  public finalize() {
    this.invAuditsService.completeAudit().then(result => {
      this.notificationService.successMsg('Physical Inventory successfully completed');
      this.navigationService.navigateTo(RouteConstants.INVENTORY_AUDIT_COMPLETED_DETAILS);
    });
  }
}
