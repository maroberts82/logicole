import {Component, Input, OnDestroy, OnInit} from '@angular/core';
import {PickDetails} from '../../models/pick-details.model';
import {PicklistManagementService} from '../services/picklist-management.service';
import {PickList} from '../../models/pick-list.model';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';

@Component({
  selector: 'lc-pick-list-report',
  templateUrl: './pick-list-report.component.html',
})
export class PickListReportComponent implements OnInit, OnDestroy {

  @Input() public pickListId: string = '';
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public pickList: PickList;
  public gettingPicklistData = true;

  constructor(public picklistManagementService: PicklistManagementService) {
  }

  public ngOnInit() {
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
