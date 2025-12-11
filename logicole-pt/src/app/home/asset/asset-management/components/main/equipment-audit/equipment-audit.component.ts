import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {AssetApiService} from '../../../services/asset-api.service';
import {AssetService} from '../../../services/asset.service';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';
import {Asset} from '../../../models/asset.model';
import {ElementConstants} from '@lc-constants/*';
import {NgForm} from '@angular/forms';
import {takeUntil} from 'rxjs/operators';
import {AuditInformation} from '../../../models/audit-information.model';

@Component({
  selector: 'lc-equipment-audit',
  templateUrl: './equipment-audit.component.html',
  styleUrls: []
})
export class EquipmentAuditComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public collapsed: boolean = false;
  public isAuditEditing: boolean = false;

  public assetCopy: Asset;
  public auditInformation: AuditInformation = new AuditInformation();
  public editRpeElement: string = ElementConstants.ASSET_MANAGEMENT_EDIT_RPE;

  @ViewChild('editAuditDataForm') public editAuditDataForm: NgForm;

  constructor(public assetApiService: AssetApiService,
              public assetService: AssetService,
              public notificationService: NotificationService,
              public utilService: UtilService) {
  }

  public ngOnInit() {
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onCancelAuditEdit() {
    this.isAuditEditing = false;
    this.assetService.editingAnyComponent = false;
    this.assetService.selectedAsset = this.assetCopy;
  }


  public onEditAuditData() {
    this.assetCopy = this.utilService.deepCopy(this.assetService.selectedAsset);
    this.isAuditEditing = true;
    this.assetService.editingAnyComponent = true;
  }

  public onSaveAuditData(): void {
    if (this.editAuditDataForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.editAuditDataForm));
    } else {
      this.auditInformation = this.assetService.selectedAsset.auditInformation;

      this.assetApiService.saveAuditInformation(this.assetService.selectedAsset.id, this.auditInformation)
        .pipe(takeUntil(this.destroy$))
        .subscribe((asset) => {
          this.assetService.selectedAsset = asset;
          this.notificationService.successMsg('Audit Data saved');
          this.isAuditEditing = false;
          this.assetService.editingAnyComponent = false;
        });
    }
  }
}
