import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {AssetService} from '../../../services/asset.service';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {LoginService, NotificationService} from '@lc-services/*';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../../../services/util.service';
import {DatePipe} from '@angular/common';
import {Subject} from 'rxjs';
import {Asset} from '../../../models/asset.model';
import {takeUntil} from 'rxjs/operators';
import {ElementConstants} from '@lc-constants/*';
import {AdditionalInformation} from '../../../models/additional-information.model';
import {AssetApiService} from '../../../services/asset-api.service';

@Component({
  selector: 'lc-additional',
  templateUrl: './additional.component.html',
  styleUrls: []
})
export class AdditionalComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public collapsed: boolean = false;
  public isAdditionalEditable: boolean = true;
  public assetCopy: Asset;
  public additionalInformation: AdditionalInformation = new AdditionalInformation();
  public isAdditionalEditing: boolean = false;

  public editRpeElement: string = ElementConstants.ASSET_MANAGEMENT_EDIT_RPE;

  @ViewChild('editAdditionalForm') public editAdditionalForm: NgForm;

  constructor(public assetApiService: AssetApiService,
              public assetService: AssetService,
              public loginService: LoginService,
              public utilService: UtilService,
              private datePipe: DatePipe,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService) {}

  public ngOnInit() {
    this.assetService.loadQaQcInspectionMethods();
    this.assetService.loadRiskFactors();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onEditAdditionalInformation() {
    this.isAdditionalEditing = true;
    this.assetService.editingAnyComponent = true;
    this.assetCopy = this.utilService.deepCopy(this.assetService.selectedAsset);
    this.initializeAdditionalInformation();
  }

  public onCancelAdditionalEdit() {
    this.isAdditionalEditing = false;
    this.assetService.editingAnyComponent = false;
    this.assetService.selectedAsset = this.assetCopy;
  }

  public onSaveAdditionalInformation(): void {
    if (this.editAdditionalForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.editAdditionalForm));
    } else {
      this.additionalInformation = this.assetService.selectedAsset.additionalInformation;

      this.assetApiService.saveAdditionalInformation(this.assetService.selectedAsset.id, this.additionalInformation)
        .pipe(takeUntil(this.destroy$))
        .subscribe((asset) => {
          this.assetService.selectedAsset = asset;
          this.notificationService.successMsg('Additional information saved');
          this.isAdditionalEditing = false;
          this.assetService.editingAnyComponent = false;
        });
    }
  }

  private initializeAdditionalInformation(): void {
    if (!this.assetService.selectedAsset.additionalInformation) {this.assetService.selectedAsset.additionalInformation = new AdditionalInformation(); }
  }
}
