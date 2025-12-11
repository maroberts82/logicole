import {ControlContainer, NgForm} from '@angular/forms';
import {Component, DoCheck, Input, OnChanges, OnInit, SimpleChanges} from '@angular/core';
import {ConflictDetail} from '../../../../item-management/models/conflict-detail.model';
import {UtilService} from '../../../../../../services/util.service';
import {Comment} from '../../../../../work-orders/models/comment.model';

@Component({
  selector: 'lc-edit-conflicts-summary',
  templateUrl: './edit-conflicts-summary.component.html',
  viewProviders: [{provide: ControlContainer, useExisting: NgForm}]
})
export class EditConflictsSummaryComponent implements OnInit, OnChanges {
  @Input() public conflictDetails: Array<ConflictDetail>;
  @Input() public showTable: boolean;
  @Input() public showObjects: boolean;
  public conflictDetailsCopy: Array<ConflictDetail>;

  constructor(private utilService: UtilService) {
    this.conflictDetails = [];
    this.showTable = true;
    this.showObjects = false;
  }

  public ngOnInit() {
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes['conflictDetails']) {
      const change = changes['conflictDetails'];
      this.conflictDetailsCopy = this.utilService.deepCopy(change.currentValue);
      if (!this.showObjects) {
        this.cleanObjectsFromConflictDetails();
      }
    }
  }

  private cleanObjectsFromConflictDetails(): void {
    this.conflictDetailsCopy.forEach((conflictDetail) => {
      if (conflictDetail.fieldType === 'object') {
        conflictDetail.initialValue = '-';
        conflictDetail.yourValue = '-';
        conflictDetail.databaseValue = '-';
      }
    });
  }
}
