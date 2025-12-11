import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {FloorPlanApiService} from '../../../../../services/floor-plan-api.service';
import {PermissionService} from '../../../../../services/permission.service';
import {UtilService} from '../../../../../services/util.service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {DrawingService} from '../../../services/drawing.service';
import {DrawingManagementTableComponent} from '../drawing-details/components/drawing-management-table/drawing-management-table.component';
import {DrawingSummary} from '../../models/drawing-summary.model';
import {Transition} from '@uirouter/core';

@Component({
  selector: 'lc-drawing-dashboard-details',
  templateUrl: './drawing-dashboard-details.component.html'
})
export class DrawingDashboardDetailsComponent implements OnInit, OnDestroy {

  @ViewChild('drawingManagementTableComponent', {static: true})
  public drawingManagementTableComponent: DrawingManagementTableComponent;

  public isLoading = false;
  public allDrawingSummaries: Array<DrawingSummary> = [];

  private floorsWithFloorPlans: boolean = false;
  private floorsWithoutFloorPlans: boolean = false;
  private discrepancyTypes: Array<string> = [];
  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private drawingService: DrawingService,
              private floorPlanApiService: FloorPlanApiService,
              private permissionService: PermissionService,
              private stateNavigationService: StateNavigationService,
              private transition: Transition,
              private utilService: UtilService) {

  }

  public ngOnInit() {
    if (this.transition.params()) {
      this.floorsWithFloorPlans = this.transition.params().floorsWithFloorPlans;
      this.floorsWithoutFloorPlans = this.transition.params().floorsWithoutFloorPlans;
      this.discrepancyTypes = this.transition.params().discrepancyTypes;
    }

    this.subscribeToRefresh();
    this.loadData();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public goBack(): void {
    this.stateNavigationService.back();
  }

  public loadData() {
    this.isLoading = true;

    if (this.floorsWithFloorPlans){
      const statsSubscription = this.floorPlanApiService.getDrawingSummariesWithFloorPlans()
        .pipe(takeUntil(this.destroy$)
        ).subscribe((response: Array<DrawingSummary>) => {
          this.allDrawingSummaries = response;
        });
      statsSubscription.add(() => this.isLoading = false);
    } else if (this.floorsWithoutFloorPlans){
      const statsSubscription = this.floorPlanApiService.getDrawingSummariesWithoutFloorPlans()
        .pipe(takeUntil(this.destroy$)
        ).subscribe((response: Array<DrawingSummary>) => {
          this.allDrawingSummaries = response;
        });
      statsSubscription.add(() => this.isLoading = false);
    } else if (this.discrepancyTypes && this.discrepancyTypes[0] === 'Outdated') {
      const statsSubscription = this.floorPlanApiService.getDrawingSummariesWithOutdatedDiscrepancies()
        .pipe(takeUntil(this.destroy$)
        ).subscribe((response: Array<DrawingSummary>) => {
          this.allDrawingSummaries = response;
        });
      statsSubscription.add(() => this.isLoading = false);
    } else if (this.discrepancyTypes) {
      const statsSubscription = this.floorPlanApiService.getDrawingSummariesWithDiscrepancyTypes(this.discrepancyTypes)
        .pipe(takeUntil(this.destroy$)
        ).subscribe((response: Array<DrawingSummary>) => {
          this.allDrawingSummaries = response;
        });
      statsSubscription.add(() => this.isLoading = false);
    } else {
      this.isLoading = false;
    }
  }

  private subscribeToRefresh() {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.drawingService.refreshDrawingManagement$,
      this.loadData.bind(this));
  }
}
