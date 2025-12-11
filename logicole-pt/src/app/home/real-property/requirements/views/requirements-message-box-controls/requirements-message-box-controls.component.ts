import {Component, Input, OnInit, ViewChild} from '@angular/core';
import {RequirementBase} from '../common/requirement.base';
import {UtilService} from '../../../../../services/util.service';
import {RequirementsService} from '../../../services/requirements.service';
import {NotificationService} from '@lc-services/*';
import {takeUntil} from 'rxjs/operators';
import {LcMessageBoxComponent} from '@lc-common-components';
import {FacilityService} from '../../../services/facility.service';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {InstallationSiteApiService} from '../../../services/installation-site-api.service';
import {InstallationSiteService} from '../../../services/installation-site.service';
import {FacilityApiService} from '../../../services/facility-api.service';
import {LocationHierarchyService} from '../../../services/location-hierarchy.service';
import {Requirement} from '../../models/requirement.model';
import {Subscription} from 'rxjs';

@Component({
  selector: 'lc-requirements-message-box-controls',
  templateUrl: './requirements-message-box-controls.component.html',
})
export class RequirementsMessageBoxControlsComponent extends RequirementBase implements OnInit {
  @Input() public requirement: Requirement;
  @ViewChild('requirementDescriptionBox', {static: true}) public requirementDescriptionBox: LcMessageBoxComponent;
  @ViewChild('requirementJustificationBox', {static: true}) public requirementJustificationBox: LcMessageBoxComponent;
  @ViewChild('requirementAnalysisBox', {static: true}) public requirementAnalysisBox: LcMessageBoxComponent;
  @ViewChild('confirmDeletePackageBox', {static: true}) public confirmDeletePackageBox: LcMessageBoxComponent;
  @ViewChild('confirmCreateProjectBox', {static: true}) public confirmCreateProjectBox: LcMessageBoxComponent;
  @ViewChild('confirmCreateWorkOrderBox', {static: true}) public confirmCreateWorkOrderBox: LcMessageBoxComponent;
  @ViewChild('isFciIndicatorBoxConfig', {static: true}) public isFciIndicatorBoxConfig: LcMessageBoxComponent;

  public editingDescription: boolean = false;
  public editingJustification: boolean = false;
  private editingDescriptionSubscription: Subscription;
  private editingJustificationSubscription: Subscription;

  public toEditRequirement: Requirement = new Requirement();

  constructor(public notificationService: NotificationService,
              public facilityService: FacilityService,
              public utilService: UtilService,
              public sidePanelService: SidePanelService,
              public requirementsService: RequirementsService,
              public installationSiteApiService: InstallationSiteApiService,
              public installationSiteService: InstallationSiteService,
              public facilityApiService: FacilityApiService,
              public locationHierarchyService: LocationHierarchyService) {
    super(requirementsService, utilService, notificationService, facilityService, facilityApiService, installationSiteService, installationSiteApiService, locationHierarchyService);
  }
  public ngOnInit() {
    this.editingDescriptionSubscription = this.requirementsService.editingDescriptionChanged$
      .asObservable()
      .pipe(takeUntil(this.destroy$))
      .subscribe((value) => {
        this.setEditing('description', value);
      });
    this.requirementsService.isRequirementDescriptionBoxOpen()
      .pipe(takeUntil(this.destroy$))
      .subscribe(boxParams => {
        if (this.requirementDescriptionBox) {
          if (boxParams.isOpen) {
            this.toEditRequirement = new Requirement(boxParams.requirement);
            this.requirementDescriptionBox.showDialog();
          } else {
            this.requirementDescriptionBox.hideDialog();
          }
        }
      });

    this.editingJustificationSubscription = this.requirementsService.editingJustificationChanged$
      .asObservable()
      .pipe(takeUntil(this.destroy$))
      .subscribe((value) => {
        this.setEditing('justification', value);
      });
    this.requirementsService.isRequirementJustificationBoxOpen()
      .pipe(takeUntil(this.destroy$))
      .subscribe(boxParams => {
        if (this.requirementJustificationBox) {
          if (boxParams.isOpen) {
            this.toEditRequirement = new Requirement(boxParams.requirement);
            this.requirementJustificationBox.showDialog();
          } else {
            this.requirementJustificationBox.hideDialog();
          }
        }
      });

    this.requirementsService.isRequirementAnalysisBoxOpen()
      .pipe(takeUntil(this.destroy$))
      .subscribe(isOpen => {
        if (this.requirementAnalysisBox) {
          if (isOpen) {
            this.requirementAnalysisBox.showDialog();
          } else {
            this.requirementAnalysisBox.hideDialog();
          }
        }
      });

    this.requirementsService.isConfirmDeletePackageBoxOpen()
      .pipe(takeUntil(this.destroy$))
      .subscribe(isOpen => {
        if (this.confirmDeletePackageBox) {
          if (isOpen) {
            this.confirmDeletePackageBox.showDialog();
          } else {
            this.confirmDeletePackageBox.hideDialog();
          }
        }
      });

    this.requirementsService.isConfirmCreateProjectBoxOpen()
      .pipe(takeUntil(this.destroy$))
      .subscribe(isOpen => {
        if (this.confirmCreateProjectBox) {
          if (isOpen) {
            this.confirmCreateProjectBox.showDialog();
          } else {
            this.confirmCreateProjectBox.hideDialog();
          }
        }
      });

    this.requirementsService.isConfirmCreateWorkOrderBoxOpen()
      .pipe(takeUntil(this.destroy$))
      .subscribe(isOpen => {
        if (this.confirmCreateWorkOrderBox) {
          if (isOpen) {
            this.confirmCreateWorkOrderBox.showDialog();
          } else {
            this.confirmCreateWorkOrderBox.hideDialog();
          }
        }
      });

    this.requirementsService.isFciIndicatorBoxOpen()
      .pipe(takeUntil(this.destroy$))
      .subscribe(isOpen => {
        if (this.isFciIndicatorBoxConfig) {
          if (isOpen) {
            this.isFciIndicatorBoxConfig.showDialog();
          } else {
            this.isFciIndicatorBoxConfig.hideDialog();
          }
        }
      });
  }

  private setEditing(component: string, value: boolean) {
    switch (component) {
      case 'description': this.editingDescription = value; break;
      case 'justification': this.editingJustification = value; break;
    }
    this.requirementsService.editingAnyComponent = value;
  }

  public closeRequirementDescriptionBox(buttonType) {
    const type: string = buttonType;
    if (type === 'OK' && this.utilService.isNullOrEmpty(this.requirement.description)) {
      this.notificationService.warningMsg('A description is required.');
    } else {
      if (type === 'OK') {
        this.requirement.description = this.toEditRequirement.description;
      }
      this.requirementsService.setRequirementDescriptionBoxOpen(false, this.requirement, this.destroy$, type);
    }
  }

  public closeRequirementAnalysisBox(buttonType) {
    const type: string = buttonType;
    this.requirementsService.setRequirementAnalysisBoxOpen(this.requirement, false, this.destroy$, type);
  }

  public closeRequirementJustificationBox(buttonType) {
    const type: string = buttonType;
    if (type === 'OK') {
      this.requirement.justification = this.toEditRequirement.justification;
    }
    this.requirementsService.setRequirementJustificationBoxOpen(false, this.requirement, this.destroy$, type);
  }

  public closeConfirmDeletePackageBox(buttonType) {
    const type: string = buttonType;
    this.requirementsService.setConfirmDeletePackageBoxOpen(this.requirement, false, type);
  }

  public closeConfirmCreateProjectBox(buttonType) {
    const type: string = buttonType;
    this.requirementsService.setConfirmCreateProjectBoxOpen(this.requirement, false, type);
  }

  public closeConfirmCreateWorkOrderBox(buttonType) {
    const type: string = buttonType;
    this.requirementsService.setConfirmCreateWorkOrderBoxOpen(this.requirement, false, type);
  }

  public onCloseIsFciIndicatorBox(buttonType) {
    const type: string = buttonType;
    this.requirementsService.setIsFciIndicatorBoxOpen(false, type);
  }
}

