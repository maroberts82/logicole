import {Component, OnDestroy, OnInit} from '@angular/core';
import {Subject} from 'rxjs';
import {Attachment} from '@lc-app-models';
import {PermissionService} from '../../../../../services/permission.service';
import {UtilService} from '../../../../../services/util.service';
import {MedicalEquipmentService} from '../../services/medical-equipment.service';
import {MedicalEquipmentApiService} from '../../services/medical-equipment-api.service';
import {takeUntil} from 'rxjs/operators';
import {ElementMedicalEquipmentConstants} from '../../constants/element-medical-equipment.constants';

@Component({
  selector: 'lc-equipment-attachments',
  templateUrl: './equipment-attachments.component.html'
})

export class EquipmentAttachmentsComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public attachments: Attachment[];
  public documentTypes: String[];
  public maxUploadSize: number = 0;
  public hasUploadPermission: boolean = false;

  constructor(private permissionService: PermissionService,
              public medicalEquipmentApiService: MedicalEquipmentApiService,
              public medicalEquipmentService: MedicalEquipmentService,
              public utilService: UtilService) {
  }

  public ngOnInit() {
    if (this.medicalEquipmentService.selectedEquipment) {
      this.attachments = this.medicalEquipmentService.selectedEquipment.attachments;
    }

    this.medicalEquipmentApiService.getMaxAttachmentSize().pipe(takeUntil(this.destroy$)).subscribe((maxUploadSize) => {
      this.maxUploadSize = maxUploadSize;
    });

    this.medicalEquipmentApiService.getDocumentTypes().pipe(takeUntil(this.destroy$)).subscribe((documentTypes) => {
      this.documentTypes = documentTypes;
    });

    this.hasUploadPermission = this.permissionService.checkElements(ElementMedicalEquipmentConstants.MEDICAL_EQUIPMENT_MANAGEMENT_EDIT_ME);
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onAddAttachment(attachment: Attachment) {
    this.medicalEquipmentApiService.saveAttachment(this.medicalEquipmentService.selectedEquipment.id, attachment).pipe(takeUntil(this.destroy$)).subscribe((savedAttachment) => {
      this.medicalEquipmentService.selectedEquipment.attachments.push(savedAttachment);
    });
  }

  public onRemoveAttachment(fileId: string): void {
    this.medicalEquipmentApiService.removeAttachment(this.medicalEquipmentService.selectedEquipment.id, fileId).pipe(takeUntil(this.destroy$)).subscribe((result) => {
      return result;
    });
  }

  public onSaveAttachment(attachment: Attachment): void {
    this.medicalEquipmentApiService.saveAttachment(this.medicalEquipmentService.selectedEquipment.id, attachment).pipe(takeUntil(this.destroy$)).subscribe((result) => {
      if (result.fileRef.fileId) {
        for (let i = 0; i < this.attachments.length; i++){
          if (this.attachments[i].fileRef.fileId === attachment.fileRef.fileId){
            this.attachments[i] = result;
          }
        }
      }
      return result;
    });
  }
}
