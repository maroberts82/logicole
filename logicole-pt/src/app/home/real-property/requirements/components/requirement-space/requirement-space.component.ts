import {Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {RequirementsService} from '../../../services/requirements.service';
import {ElementConstants, RouteConstants, RouteInfo} from '@lc-constants/*';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {UtilService} from '../../../../../services/util.service';
import {takeUntil} from 'rxjs/operators';
import {SpaceRef} from '../../../space/models/space-ref.model';
import {ZoneRef} from '../../../space/models/zone-ref.model';
import {LcRoomSelectionControlComponent} from '../../../components/lc-room-selection-control/lc-room-selection-control.component';
import {LcZoneSelectionControlComponent} from '../../../components/lc-zone-selection-control/lc-zone-selection-control.component';
import {ButtonTypeEnum} from '@lc-common-components';
import {Requirement} from '../../models/requirement.model';

@Component({
  selector: 'lc-requirement-space',
  templateUrl: './requirement-space.component.html'
})
export class RequirementSpaceComponent implements OnInit, OnDestroy {
  @Input() public newRequirement: boolean = false;
  @Input() public requirement: Requirement;
  @Input() public isEditable: boolean = true;
  @Input() public hasInterimFacilityNumber: boolean = true;

  @Output() private saveRoomsClicked = new EventEmitter<SpaceRef[]>();
  @Output() private saveZonesClicked = new EventEmitter<ZoneRef[]>();
  @Output() private spaceChanges = new EventEmitter<Requirement>();

  @ViewChild('roomSelectionControlComponent') public roomSelectionControlComponent: LcRoomSelectionControlComponent;
  @ViewChild('zoneSelectionControlComponent') public zoneSelectionControlComponent: LcZoneSelectionControlComponent;

  private spaceRefsToSave: SpaceRef[] = [];
  private zoneRefsToSave: ZoneRef[] = [];

  public editPermissions: string = ElementConstants.REAL_PROPERTY_REQUIREMENT_SPACE_EDIT;
  public navigateToOnMissingParentRecord: RouteInfo = RouteConstants.REAL_PROPERTY_REQUIREMENTS_MANAGEMENT;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public requirementsService: RequirementsService,
              private navigationService: StateNavigationService,
              public utilService: UtilService) {
  }

  public ngOnInit(): void {
    if (this.utilService.isNullOrEmpty(this.requirement.id)) {
      this.navigationService.navigateTo(this.navigateToOnMissingParentRecord);
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public roomEditingChanged(editingChanged) {
    this.requirementsService.editingAnyComponent = editingChanged;
  }

  public onConfirmSaveRooms(spaceRefs): void {
    this.spaceRefsToSave = spaceRefs;
    if (this.requirementsService.requirementHasAssociatedWorkOrder(this.requirement)) {
      this.saveRoomsClicked.emit(spaceRefs);
    } else {
      this.saveRooms(ButtonTypeEnum.OK);
    }
  }

  public saveRooms(buttonType: ButtonTypeEnum): void {
    const roomSelectionControlComponent = this.roomSelectionControlComponent;
    if (ButtonTypeEnum.OK === buttonType) {
      this.requirementsService.saveRequirementRooms(this.requirement, this.spaceRefsToSave)
        .pipe(
          takeUntil(this.destroy$)
        )
        .subscribe(requirement => this.spaceChanges.next(requirement));
    } else {
      roomSelectionControlComponent.cancelEditRooms();
      roomSelectionControlComponent.populateRoomList();
    }
    this.spaceRefsToSave = [];
  }

  public zoneEditingChanged(editingChanged) {
    this.requirementsService.editingAnyComponent = editingChanged;
  }

  public onConfirmSaveZones(zoneRefs): void {
    this.zoneRefsToSave = zoneRefs;
    if (this.requirementsService.requirementHasAssociatedWorkOrder(this.requirement)) {
      this.saveZonesClicked.emit(zoneRefs);
    } else {
      this.saveZones(ButtonTypeEnum.OK);
    }
  }

  public saveZones(buttonType: ButtonTypeEnum): void {
    const zoneSelectionControlComponent = this.zoneSelectionControlComponent;
    if (ButtonTypeEnum.OK === buttonType) {
      this.requirementsService.saveRequirementZones(this.requirement, this.zoneRefsToSave)
        .pipe(
          takeUntil(this.destroy$)
        )
        .subscribe(requirement => this.spaceChanges.next(requirement));
    } else {
      zoneSelectionControlComponent.cancelEditZones();
      zoneSelectionControlComponent.populateZoneList();
    }
    this.zoneRefsToSave = [];
  }

}
