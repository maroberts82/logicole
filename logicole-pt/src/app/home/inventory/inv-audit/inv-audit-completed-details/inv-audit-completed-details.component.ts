import {Component, OnInit} from '@angular/core';
import {InvAuditsService} from '../services/inv-audits.service';
import {InvAudit} from '../models/inv-audit.model';
import {RouteConstants} from '@lc-constants/*';
import {StateNavigationService} from 'app/services/state-navigation.service';
import {InvAuditCount} from '../models/inv-audit-count.model';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';

@Component({
  selector: 'lc-inv-audit-completed-details',
  templateUrl: './inv-audit-completed-details.component.html'
})
export class InvAuditCompletedDetailsComponent implements OnInit {

  private destroy$: Subject<boolean> = new Subject<boolean>();
  private selectedCompletedAudit: InvAudit;
  public countList: InvAuditCount[] = [];
  public collapseScopeSection: boolean = false;
  public collapseItemsAffectedSection: boolean = false;

  public PAGE_SIZE: number = 10;
  public listStartIndex;
  public listEndIndex;

  constructor(public invAuditsService: InvAuditsService,
              private navigationService: StateNavigationService) {
  }

  public ngOnInit() {
    this.selectedCompletedAudit = this.invAuditsService.getSelectedAudit();
    this.invAuditsService.getFinalizeListByAudit(this.invAuditsService.getSelectedAudit().id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(countList => {
      for (let i = 0; i < countList.length; i++) {
        if (countList[i].adjustedQuantity !== 0) {
          this.countList.push(countList[i]);
        }
      }
    });

    this.listStartIndex = 0;
    this.listEndIndex = this.PAGE_SIZE;
  }

  public goBack() {
    this.navigationService.navigateTo(RouteConstants.INVENTORY_AUDIT);
  }

}
