import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {MedicalEquipmentService} from '../../../services/medical-equipment.service';
import {UtilService} from '../../../../../../services/util.service';
import {Subject} from 'rxjs';
import {MedicalEquipmentApiService} from '../../../services/medical-equipment-api.service';
import {NotificationService} from '@lc-services/*';
import {NgForm} from '@angular/forms';
import {AssetService} from '../../../../asset-management/services/asset.service';

@Component({
  selector: 'lc-owner-custodian',
  templateUrl: './owner-custodian.component.html'
})
export class OwnerCustodianComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public collapsed: boolean = false;

  @ViewChild('editOwnerCustodianInformationForm') public editOwnerCustodianInformationForm: NgForm;

  constructor(public medicalEquipmentApiService: MedicalEquipmentApiService,
              public medicalEquipmentService: MedicalEquipmentService,
              public utilService: UtilService,
              private notificationService: NotificationService,
              public assetService: AssetService) {
  }

  public ngOnInit() {
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

}
