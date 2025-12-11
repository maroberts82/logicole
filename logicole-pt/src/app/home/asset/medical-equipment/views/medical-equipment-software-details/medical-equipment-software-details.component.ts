import {Component, OnDestroy, OnInit} from '@angular/core';
import {Subject} from 'rxjs';
import {MedicalEquipmentService} from '../../services/medical-equipment.service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {Transition} from '@uirouter/core';
import {takeUntil} from 'rxjs/operators';
import {RouteMedicalEquipmentConstants} from '../../constants/route-medical-equipment.constants';
import {UtilService} from '../../../../../services/util.service';

@Component({
  selector: 'lc-medical-equipment-software-details',
  templateUrl: './medical-equipment-software-details.component.html',
  styleUrls: []
})
export class MedicalEquipmentSoftwareDetailsComponent implements OnInit , OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public medicalEquipmentService: MedicalEquipmentService,
              private navigationService: StateNavigationService,
              private transition: Transition,
              private utilService: UtilService) {
    this.medicalEquipmentService.editingAnySoftwareComponent = false;
  }

  public ngOnInit() {
    if (this.transition.params() && this.transition.params().id) {
      this.loadEquipmentSoftware(this.transition.params().id);
    } else if (this.medicalEquipmentService.selectedSoftware
        && !this.utilService.isStringNullOrEmpty(this.medicalEquipmentService.selectedSoftware.id)) {
        this.loadEquipmentSoftware(this.medicalEquipmentService.selectedSoftware.id);
    } else {
      this.navigationService.navigateToState(RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_SOFTWARE);
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onGoBack(): void {
    this.navigationService.back();
  }

  public loadEquipmentSoftware(id: string): void {
    this.medicalEquipmentService.selectedSoftware = null;
    this.medicalEquipmentService.getEquipmentSoftwareById(id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(record => {
        if (record) {
          this.medicalEquipmentService.setSelectedEquipmentSoftware(record);
        } else {
          this.navigationService.navigateToState(RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_SOFTWARE);
        }
      });
  }

  public scrollToTop(): void {
    window.scrollTo(0, 0);
  }

}
