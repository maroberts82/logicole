import {Component, Input, OnDestroy, OnInit} from '@angular/core';
import {PickDetails} from '../../models/pick-details.model';
import {PicklistManagementService} from '../../picklist-management/services/picklist-management.service';
import {PickList} from '../../models/pick-list.model';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {PrintService} from '@lc-common-components';

@Component({
  selector: 'lc-pick-list-reprint-report',
  templateUrl: './pick-list-reprint-report.component.html',
})
export class PickListReprintReportComponent implements OnInit, OnDestroy {

  @Input() public pickListId: string = '';
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public pickList: PickList;
  public gettingPicklistData = true;
  private picklistIndex: number;

  constructor(public printService: PrintService,
    public picklistManagementService: PicklistManagementService) {
  }

  public ngOnInit() {
    // this.picklistManagementService.picklistIndex = 0;
    this.loadData(this.pickListId ? this.pickListId : this.picklistManagementService.pickListId);
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }


  public trackActiveData(index: number, data: PickDetails) {
    return data.pickDetailId;
  }

  private loadData(pickListId: string) {
    this.gettingPicklistData = true;
    this.picklistManagementService.getPickListReportDataById(pickListId)
      .pipe(takeUntil(this.destroy$))
      .subscribe(pList => {
        this.pickList = pList;
        this.gettingPicklistData = false;
        });
  }

}
