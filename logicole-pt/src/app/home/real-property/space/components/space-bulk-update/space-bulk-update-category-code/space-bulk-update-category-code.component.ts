import {Component, OnDestroy, OnInit} from '@angular/core';
import {Subject} from 'rxjs';
import {UtilService} from '../../../../../../services/util.service';
import {SpaceService} from '../../../../services/space.service';
import {SpaceBulkUpdateService} from '../../../../services/space-bulk-update.service';
import {CategoryCode} from '../../../../models/category-code.model';

@Component({
  selector: 'lc-space-bulk-update-category-code',
  templateUrl: './space-bulk-update-category-code.component.html',
  styles: []
})
export class SpaceBulkUpdateCategoryCodeComponent implements OnInit, OnDestroy {

  public areRoomsInSameFacility: boolean = false;
  public roomsNotInSameFacilityError: string = 'When doing a category code bulk update, the selected rooms must all be in the same facility.';

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public utilService: UtilService,
              public spaceService: SpaceService,
              public spaceBulkUpdateService: SpaceBulkUpdateService) {
  }

  public ngOnInit() {
    this.areRoomsInSameFacility = this.spaceBulkUpdateService.areRoomsInSameFacility();
    this.spaceService.facilityFunctionCategoryCodes = this.spaceService.removeDuplicateCategoryCodes(this.spaceService.facilityFunctionCategoryCodes);
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public categoryCodeChanged(): void {
    if (this.utilService.isNullOrEmpty(this.spaceBulkUpdateService.roomCategoryCodeUpdate)) {
      this.spaceBulkUpdateService.roomCategoryCodeUpdate = new CategoryCode();
    }
    this.spaceBulkUpdateService.selectedServiceAgencyCode = this.spaceBulkUpdateService.roomCategoryCodeUpdate.serviceAgencyCode;
  }
}
