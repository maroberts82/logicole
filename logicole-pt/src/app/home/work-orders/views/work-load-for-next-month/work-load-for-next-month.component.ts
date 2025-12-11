import {ChangeDetectorRef, Component, OnInit} from '@angular/core';
import {WorkLoadSearchCriteria} from '../../models/work-load-search-criteria.model';
import {WorkLoadFilters} from '../../models/work-load-filters.model';
import {Transition} from '@uirouter/core';
import {RouteConstants, RouteInfo} from '@lc-constants/*';
import {WorkLoadBulkUpdateService} from '../../services/work-load-bulk-update.service';

@Component({
  selector: 'lc-work-load-for-next-month',
  templateUrl: './work-load-for-next-month.component.html'
})
export class WorkLoadForNextMonthComponent implements OnInit {
  public searchCriteria: WorkLoadSearchCriteria;
  public readOnlyFilters: WorkLoadFilters = {dateRange: true};
  public requiredFilters: WorkLoadFilters = {dateRange: true, installation: false};
  public readonly WORK_LOAD_FOR_NEXT_MONTH_BULK_UPDATE: RouteInfo = RouteConstants.WORK_LOAD_FOR_NEXT_MONTH_BULK_UPDATE;
  public availableFilters: WorkLoadFilters = {
    dateRange: false,
    installation: true,
    site: true,
    facility: true,
    businessContact: true,
    frequency: true
  };

  constructor(private transition: Transition,
              private workLoadBulkUpdateService: WorkLoadBulkUpdateService,
              private cdr: ChangeDetectorRef) {
  }

  public ngOnInit() {
    this.searchCriteria = new WorkLoadSearchCriteria();
    this.cdr.detectChanges();
    if (this.transition.params()) {
      if (this.transition.params().fromDate) {
        this.searchCriteria.fromDate = this.transition.params().fromDate;
      }

      if (this.transition.params().toDate) {
        this.searchCriteria.toDate = this.transition.params().toDate;
      }

      if (this.transition.params().searchCriteria) {
        this.searchCriteria = this.transition.params().searchCriteria;
      }
    }
    this.workLoadBulkUpdateService.buildWorkLoadNextMonthFieldOptions();
  }

}
