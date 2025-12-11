import {Component, Input, OnChanges, OnDestroy, OnInit} from '@angular/core';
import {Subject} from 'rxjs';
import {takeUntil, tap} from 'rxjs/operators';
import {ElementConstants, RouteConstants, RouteInfo} from '@lc-constants/*';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {SpaceRef} from '../../space/models/space-ref.model';
import {UtilService} from '../../../../services/util.service';
import {PermissionService} from '../../../../services/permission.service';
import {SpaceService} from '../../services/space.service';
import {SpaceApiService} from '../../services/space-api.service';
import {OccupantSummary} from '../../space/models/occupant-summary.model';

@Component({
  selector: 'lc-occupant-selection-control',
  templateUrl: './lc-occupant-selection-control.component.html'
})
export class LcOccupantSelectionControlComponent implements OnInit, OnDestroy, OnChanges {
  @Input() public parentRecordId: string;
  @Input() public panelCollapsed: boolean = false;
  @Input() public spaceRefs: SpaceRef[] = [];
  @Input() private navigateToOnMissingParentRecord: RouteInfo;

  public isLoading: boolean = false;
  public canViewOccupant = false;
  public occupantSummaries: OccupantSummary[] = [];

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private permissionService: PermissionService,
              private spaceApiService: SpaceApiService,
              private spaceService: SpaceService,
              private stateNavigationService: StateNavigationService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    if (this.utilService.isNullOrEmpty(this.parentRecordId)) {
      this.stateNavigationService.navigateTo(this.navigateToOnMissingParentRecord);
    }

    this.canViewOccupant = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SPACE_OCCUPANTS_VIEW);
    this.populateOccupantList();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public ngOnChanges(): void {
    this.populateOccupantList();
  }

  public populateOccupantList() {
    this.isLoading = true;
    this.occupantSummaries = [];
    if (this.spaceRefs && this.spaceRefs.length > 0) {
      const roomIds: string[] = [];
      this.spaceRefs.forEach(spaceRef => {
        roomIds.push(spaceRef.id);
      });
      if (roomIds.length > 0) {
        this.spaceApiService.getOccupantsByRoomIds(roomIds)
          .pipe(
            tap(() => {
              this.isLoading = false;
            }),
            takeUntil(this.destroy$))
          .subscribe(occupantSummaries => {
            this.occupantSummaries = this.utilService.sortByName(occupantSummaries, 'customerId');
            for (let i = 0; i < occupantSummaries.length; i++) {
              this.occupantSummaries[i].isActiveFormatted = this.utilService.getActiveFormatted(occupantSummaries[i].isActive);
            }
          });
      }
    }
  }

  public selectOccupantSummary(selectedOccupant: OccupantSummary): void {
    if (selectedOccupant != null) {
      this.spaceApiService.getOccupantById(selectedOccupant.occupantId)
        .pipe(takeUntil(this.destroy$))
        .subscribe(occupant => {
          this.spaceService.setSelectedOccupant(occupant);
          this.spaceService.selectedOccupants = [];
          this.stateNavigationService.navigateTo(RouteConstants.REAL_PROPERTY_SPACE_OCCUPANTS_VIEW);
        });
    }
  }
}

