import {
  Component,
  EventEmitter,
  Input,
  OnInit,
  Output,
  OnChanges
} from '@angular/core';
import {ProductDocument} from '../../../../abi-search/models/product-document';
import {LoggerService} from '@lc-logger-service';
import {UtilService} from '../../../../../services/util.service';
import {Attachment, FileRef} from '@lc-app-models';
import {FileManagerService} from '../../../../../services/file-manager.service';
import {AbiStagingManagementApiService} from '../../services/abi-staging-management-api.service';
import {DropDownListsApiService} from '../../../../catalog/services/drop-down-lists-api/drop-down-lists-api.service';

@Component({
  selector: 'lc-product-documentation-list',
  templateUrl: './product-documentation-list.component.html'
})
export class ProductDocumentationListComponent implements OnInit, OnChanges {

  @Input()
  public pdlId: string;
  @Input()
  public pdlLabel: string;
  @Input()
  public pdlModel: Array<ProductDocument>;
  @Input()
  public pdlDisabled: boolean;
  @Input()
  public isReadOnly: boolean;

  @Output()
  public pdlModelUpdated: EventEmitter<ProductDocument[]> = new EventEmitter<ProductDocument[]>();
  // Temp attachments to show completed upload(s)
  public attachments: Attachment[] = [];
  public productDocumentationListSummary: string = '0 items.';
  public showPanel: boolean = true;
  public productDocumentation: any = null;
  public maxUploadSize: number;

  constructor(private logger: LoggerService,
              private fileManagerService: FileManagerService,
              public abiDropDownListsService: DropDownListsApiService,
              public abiStagingManagementApiService: AbiStagingManagementApiService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.fileManagerService.getMaxPostSize().subscribe((result) => {
      this.maxUploadSize = result;
    });

  }

  public ngOnChanges() {
    this.createAttachmentList();
    this.updateProductDocumentationListSummary();
  }

  public onClick(): void {
    this.showPanel = !this.showPanel;
  }

  private updateProductDocumentationListSummary(): void {
    if (this.pdlModel != null) {
      this.productDocumentationListSummary = this.pdlModel.length + ' items.';
    }
  }

  private createAttachmentList(): void {
    this.attachments = [];
    if (this.pdlModel != null) {
      for (const pdlModelItem of this.pdlModel) {
        const attachment = new Attachment();
        if (!this.utilService.isStringNullOrEmpty(pdlModelItem.documentName)) {
          attachment.description = pdlModelItem.documentName;
        }
        if (!this.utilService.isStringNullOrEmpty(pdlModelItem.documentType)) {
          attachment.category = pdlModelItem.documentType;
        }
        attachment.fileRef = new FileRef();
        attachment.fileRef.fileId = pdlModelItem.documentURL;
        attachment.fileRef.uploadedFileName = pdlModelItem.fileName;
        this.attachments.push(attachment);
      }

      const fileIds: string[] = [];
      for (const pdlModelItm of this.pdlModel) {
        fileIds.push(pdlModelItm.documentURL);
      }
      this.abiStagingManagementApiService.getFileRefsByIds(fileIds)
        .subscribe((fileRefs: FileRef[]) => {
          for (const fileRef of fileRefs) {
            const attachMatch = this.attachments.find(attach => attach.fileRef.fileId === fileRef.fileId);
            attachMatch.fileRef.uploadDateTime = fileRef.uploadDateTime;
            attachMatch.fileRef.uploadedByName = fileRef.uploadedByName;
            attachMatch.fileRef.fileSize = fileRef.fileSize;
          }
        });
    }
  }

  private addAttachmentToModel(): void {
    if (this.pdlModel != null) {
      this.pdlModel = [];
      for (const attachment of this.attachments) {
        const uploadedFile = attachment.fileRef;
        const item = {
          'documentName': attachment.description,
          'fileName': uploadedFile.uploadedFileName,
          'documentType': attachment.category,
          'documentURL': uploadedFile.fileId
        };

        this.pdlModel.push(item);
      }
      this.pdlModelUpdated.emit(this.pdlModel);
      this.updateProductDocumentationListSummary();
    }
  }

  public addAttachment(newAttachment: Attachment): void {
    this.attachments.push(newAttachment);
    this.addAttachmentToModel();
  }

  public saveAttachment(updatedAttachment: Attachment): void {
    if (this.pdlModel != null) {
      const updatedItem = this.pdlModel.find(doc => doc.documentURL === updatedAttachment.fileRef.fileId);
      updatedItem.fileName = updatedAttachment.fileRef.uploadedFileName;
      updatedItem.documentName = updatedAttachment.description;
      updatedItem.documentType = updatedAttachment.category;

      this.pdlModelUpdated.emit(this.pdlModel);
      this.updateProductDocumentationListSummary();

      const attachmentToUpdateIdx = this.attachments.findIndex(attach => attach.fileRef.fileId === updatedAttachment.fileRef.fileId);
      this.attachments.splice(attachmentToUpdateIdx, 1, updatedAttachment);
    }
  }

  public removeAttachment(fileId: string): void {
    const index = this.pdlModel.findIndex(doc => doc.documentURL === fileId);
    this.pdlModel.splice(index, 1);
    this.pdlModelUpdated.emit(this.pdlModel);
    this.updateProductDocumentationListSummary();
  }
}
