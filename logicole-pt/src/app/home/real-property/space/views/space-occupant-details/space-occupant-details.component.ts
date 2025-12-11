import {Component, Input, OnInit, ViewChild} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {PermissionService} from '../../../../../services/permission.service';
import {SpaceService} from '../../../services/space.service';
import {MessageBoxConfiguration} from '@lc-app-models';
import {LcMessageBoxComponent} from '@lc-common-components';
import {Occupant} from '../../models/occupant.model';
import {SpaceOccupantsCoreComponent} from '../../components/space-occupants-core/space-occupants-core.component';
import {ElementConstants} from '../../../../../constants';

@Component({
  selector: 'lc-space-occupant-details',
  templateUrl: './space-occupant-details.component.html'
})
export class SpaceOccupantDetailsComponent implements OnInit {

  @Input() public newOccupant: boolean = false;

  @ViewChild('spaceOccupantsCore') public spaceOccupantsCore: SpaceOccupantsCoreComponent;

  public isOccupantHeaderEditable: boolean = false;
  public occupantHeaderEdit: Occupant;
  public canEditRecordStatus: boolean = false;
  public currentPage: number = 1;

  @ViewChild('confirmOccupantIsActiveBox', {static: true}) public confirmOccupantIsActiveBox: LcMessageBoxComponent;
  public confirmOccupantIsActiveBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false,
    showLargeModal: false,
    allowEscapeToClose: false,
    allowBackdropClickToClose: false
  };

  constructor(private logger: LoggerService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              public spaceService: SpaceService,
              private permissionService: PermissionService) {
  }

  public ngOnInit() {
    if (this.newOccupant) {
      this.occupantHeaderEdit = new Occupant();
      this.occupantHeaderEdit.isActive = true;
    } else {
      // when the user selects a Occupant from Space Occupants
      this.occupantHeaderEdit = new Occupant(this.spaceService.selectedOccupant);
      this.canEditRecordStatus = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SPACE_OCCUPANT_RECORD_STATUS_EDIT);
    }
    this.scrollToTop();
  }

  public goBack() {
    this.navigationService.back();
  }

  public goToOccupantHeaderEdit(): void {
    this.occupantHeaderEdit = new Occupant(this.spaceService.selectedOccupant);
    this.isOccupantHeaderEditable = true;
  }

  public scrollToTop() {
    window.scrollTo(0, 0);
  }

  private setOccupantHeader(occupantHeader: Occupant): void {
    this.spaceService.selectedOccupant = occupantHeader;
  }

  public confirmOccupantInactive(action: string) {
    if (this.canEditRecordStatus && action === 'Yes') {
      if (this.spaceService.selectedOccupant.isActive) {
        this.spaceService.setOccupantInactive(this.spaceService.selectedOccupant.id).subscribe(occupant => {
          this.occupantHeaderEdit.isActive = occupant.isActive;
          this.spaceService.selectedOccupant.isActive = occupant.isActive;
          this.notificationService.successMsg('Record has been set to Inactive');
        }, (errResponse: any) => {
          this.occupantHeaderEdit.isActive = this.spaceService.selectedOccupant.isActive;
        });
      } else {
        this.spaceService.setOccupantActive(this.spaceService.selectedOccupant.id).subscribe(occupant => {
          this.occupantHeaderEdit.isActive = occupant.isActive;
          this.spaceService.selectedOccupant.isActive = occupant.isActive;
          this.notificationService.successMsg('Record has been set to Active');
        }, (errResponse: any) => {
          this.occupantHeaderEdit.isActive = this.spaceService.selectedOccupant.isActive;
        });
      }
    } else {
      this.occupantHeaderEdit.isActive = this.spaceService.selectedOccupant.isActive;
    }
  }

  public showConfirmOccupantActiveBox(): void {
    if (this.canEditRecordStatus) {
      this.confirmOccupantIsActiveBox.showDialog();
    }
  }

  public currentOccupantChanged(index: number): void {
    this.spaceService.currentOccupantChanged(index);
    this.spaceService.setSelectedOccupant(this.spaceService.selectedOccupants[this.spaceService.currentOccupantPosition]);
  }

  public isPaginationVisible(): boolean {
    return this.spaceService.selectedOccupants.length > 1 && !this.newOccupant && !this.spaceService.editingAnyOccupantComponent;
  }
}
