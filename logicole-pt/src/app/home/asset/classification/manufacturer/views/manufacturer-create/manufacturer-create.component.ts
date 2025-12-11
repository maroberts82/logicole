import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {ManufacturerDetail} from '../../models/manufacturer-detail.model';
import {NgForm} from '@angular/forms';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {RouteConstants} from '@lc-constants/*';
import {AssetClassificationApiService} from '../../../services/asset-classification-api.service';

@Component({
  selector: 'manufacturer-create',
  templateUrl: './manufacturer-create.component.html',
  styles: [
  ]
})
export class ManufacturerCreateComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public manufacturer: ManufacturerDetail = new ManufacturerDetail();

  @ViewChild('createManufacturerForm', { static: false })
  public createManufacturerForm: NgForm;

  constructor(private assetClassificationApiService: AssetClassificationApiService,
              public navigationService: StateNavigationService,
              public notificationService: NotificationService,
              private utilService: UtilService) { }

  public ngOnInit(): void {
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public save(): void {
    if (this.createManufacturerForm.valid) {
      this.assetClassificationApiService.createManufacturer(this.manufacturer)
        .pipe(takeUntil(this.destroy$))
        .subscribe((result: ManufacturerDetail) => {
            this.notificationService.successMsg('Manufacturer created');
            this.manufacturer = new ManufacturerDetail();
            this.navigationService.navigateToStateWithDataParameters(RouteConstants.EQUIPMENT_MANUFACTURER_DETAILS, {id: result.id});
          }
        );
    } else {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.createManufacturerForm));
    }

  }

  public back(): void {
    this.manufacturer = new ManufacturerDetail();
    this.navigationService.back();
  }

}
