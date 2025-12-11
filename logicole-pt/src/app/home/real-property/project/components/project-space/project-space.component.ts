import {Component, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {ProjectService} from '../../../services/project.service';
import {ElementConstants, RouteConstants, RouteInfo} from '@lc-constants/*';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {SpaceRef} from '../../../space/models/space-ref.model';
import {UtilService} from '../../../../../services/util.service';
import {NotificationService} from '@lc-services/*';
import {PermissionService} from '../../../../../services/permission.service';
import {Project} from '../../models/project.model';

class SpaceRefWrapper extends SpaceRef {
  public text?: string;
}
@Component({
  selector: 'lc-project-space',
  templateUrl: './project-space.component.html'
})
export class ProjectSpaceComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  @Input() public newProject: boolean = false;
  @Input() public project: Project;
  @Input() public isEditable: boolean;

  public editRoomsPermission: string = ElementConstants.REAL_PROPERTY_PROJECT_ROOM_UPDATE;
  public hasEditRoomsPermission: boolean = false;
  public editZonesPermission: string = ElementConstants.REAL_PROPERTY_PROJECT_ZONE_UPDATE;
  public hasEditZonesPermission: boolean = false;
  public navigateToOnMissingParentRecord: RouteInfo = RouteConstants.REAL_PROPERTY_PROJECT_MANAGEMENT;
  public editingRooms: boolean = false;
  public editingZones: boolean = false;

  public selectedRoomOptions: SpaceRefWrapper[] = [];
  constructor(public projectService: ProjectService,
              private navigationService: StateNavigationService,
              private permissionService: PermissionService,
              private notificationService: NotificationService,
              public utilService: UtilService) {
  }

  public ngOnInit() {
    if (this.utilService.isNullOrEmpty(this.project.id)) {
      this.navigationService.navigateTo(this.navigateToOnMissingParentRecord);
    }
    this.hasEditRoomsPermission = this.permissionService.checkElements(this.editRoomsPermission);
    this.hasEditZonesPermission = this.permissionService.checkElements(this.editZonesPermission);
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public setEditing(component: string, value: boolean) {
    switch (component) {
      case 'rooms': this.editingRooms = value; break;
      case 'zones': this.editingZones = value; break;
    }
    this.projectService.editingChanged$.next(value);
  }

  public saveRooms(spaceRefs) {
    this.projectService.saveProjectRooms(spaceRefs, this.project.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(project => {
        this.setEditing('rooms', false);
        this.notificationService.successMsg('Rooms saved successfully.');
      });
  }

  public saveZones(zoneRefs) {
    this.projectService.saveProjectZones(zoneRefs, this.project.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(project => {
        this.setEditing('zones', false);
        this.notificationService.successMsg('Zones saved successfully.');
      });
  }
}
