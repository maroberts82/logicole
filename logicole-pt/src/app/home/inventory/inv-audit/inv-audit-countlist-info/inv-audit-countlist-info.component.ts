import {Component, Input, OnInit} from '@angular/core';
import {InvAuditsService} from '../services/inv-audits.service';
import {InvAuditCount} from '../models/inv-audit-count.model';
import {InventoryService} from '../../services/inventory.service';
import {InvStratificationRef} from '../../models/inv-stratification-ref.model';
import {NotificationService} from '@lc-services/*';
import {InvStratification} from '../../models/inv-stratification.model';
import {UtilService} from '../../../../services/util.service';

@Component({
  selector: 'inv-audit-countlist-info',
  templateUrl: './inv-audit-countlist-info.component.html',
  styleUrls: []
})
export class InvAuditCountlistInfoComponent implements OnInit {

  @Input() public countType: string = 'In Progress';

  public showTransfer: boolean[] = [];
  public stratificationRefs: InvStratificationRef[] = [];

  public PAGE_SIZE: number = 10;
  public listStartIndex;
  public listEndIndex;

  constructor(public invAuditsService: InvAuditsService,
              private inventoryService: InventoryService,
              private notificationService: NotificationService,
              private utilService: UtilService) {
  }

  public ngOnInit() {
    for (let i = 0; i < this.getCountlistByStorageArea().length; i++) {
      this.showTransfer.push(false);
    }

    this.inventoryService.getStratificationStates().then((result) => {
      this.stratificationRefs = result;
    });

    this.listStartIndex = 0;
    this.listEndIndex = this.PAGE_SIZE;
  }

  public checkCountListData(){
    // todo: check data input
  }

  public getCountlistByStorageArea(): InvAuditCount[] {
    if (!this.invAuditsService.selectedCountStorageArea) {
      return [];
    }

    const countList = this.invAuditsService.selectedCountListByStorageArea[this.invAuditsService.selectedCountStorageArea.id];
    if (!countList) {
      return [];
    }
    return countList;
  }

  public deleteAuditCount(auditCount: InvAuditCount) {
    this.invAuditsService.deleteAuditCount(auditCount).then((result) => {
      this.notificationService.successMsg('Count was successfully removed');
    });
  }

  public transferAuditCount(auditCount: InvAuditCount, selectedStratification: InvStratification) {
    if (selectedStratification) {
      const transferCount: InvAuditCount = this.utilService.deepCopy(auditCount);
      transferCount.stratificationRef.id = selectedStratification.id;
      transferCount.stratificationRef.name = selectedStratification.name;
      this.invAuditsService.transferAuditCount(transferCount).then((result) => {
        if (result) {
          this.notificationService.successMsg('Transfer was successful');
        }
      });
    } else {
      this.notificationService.warningMsg('Please select a stratification state');
    }
  }

  public requireSupervisorConcur(count: InvAuditCount) {
    if (count.researchQuantity && count.researchQuantity.toString().length !== 0) {
      return Math.abs(count.researchQuantity - count.onHandQty) * count.unitOfInventoryPrice > 5000;
    } else {
      return false;
    }
  }
}
