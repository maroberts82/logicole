import {Component, EventEmitter, Input, OnChanges, OnInit, Output, SimpleChanges} from '@angular/core';
import {ProductDocument} from '../../../../../abi-search/models/product-document';
import {LoggerService} from '@lc-logger-service';
import {Attachment, FileRef} from '@lc-app-models';
import {FileManagerService} from '../../../../../../services/file-manager.service';
import {UtilService} from '../../../../../../services/util.service';
import {Item} from '../../../../models/item.model';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../../services/permission.service';
import {takeUntil} from 'rxjs/operators';
import {ItemService} from '../../../../item-management/services/item.service';
import {Subject} from 'rxjs';
import {ItemUpdateService} from '../../../../item-management/services/item-update.service';
import {LoginService} from '@lc-services/*';
import {ExpandCollapseEditService} from '../../form-controls/lc-expand-collapse-with-edit/services/expand-collapse-edit.service';

@Component({
  selector: 'lc-product-documentation',
  templateUrl: './product-documentation.component.html'
})
export class ProductDocumentationComponent implements OnInit, OnChanges {

  @Input() public inputId: string;
  @Input() public label: string;
  @Input() public item: Item;
  @Input() public disabled: boolean;
  @Input() public isReadOnly: boolean;
  @Input() public itemDropDownListsService;
  @Input() public itemManagementService;
  // 'item', 'catalog', 'abi', 'sourcing'
  @Input() public pageDisplayMode: string = 'item';

  public labels: any = {};
  public editItemProductDocumentation: string = ElementConstants.CATALOG_ITEM_PRODUCT_DOCUMENTATION_UPDATE;
  public showEditButton: boolean = false;
  public showSaveCancelButtons: boolean = false;
  public hasEditPrivileges: boolean = false;

  @Output() public productDocumentationUpdated: EventEmitter<ProductDocument[]> = new EventEmitter<ProductDocument[]>();

  // Temp attachments to show completed upload(s)
  public attachments: Attachment[] = [];
  public productDocumentationListSummary: string = '0 items.';
  public showPanel: boolean = true;
  public productDocumentation: any = null;
  public maxUploadSize: number;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              public fileManagerService: FileManagerService,
              public itemService: ItemService,
              private utilService: UtilService,
              public itemUpdateService: ItemUpdateService,
              public expandCollapseEditService: ExpandCollapseEditService,
              protected permissionService: PermissionService,
              private loginService: LoginService) {
    this.labels = {
      productDocumentation: 'Attached Documents',
    };
  }

  public ngOnInit(): void {
    this.showEditButton = false;
    this.hasEditPrivileges = false;
    this.fileManagerService.getMaxPostSize().subscribe((result) => {
      this.maxUploadSize = result;
    });
  }

  public ngOnChanges(changes: SimpleChanges) {
    this.createAttachmentList();
    this.updateProductDocumentationListSummary();
    if (changes['item']) {
      const change = changes['item'];
      if (change && !this.utilService.isNullOrUndefined(this.item)) {
        this.onItemChanged();
      }
    }
  }

  public onClick(): void {
    this.showPanel = !this.showPanel;
  }

  private updateProductDocumentationListSummary(): void {
    if (!this.utilService.isNullOrUndefined(this.item) && !this.utilService.isNullOrEmpty(this.item.productDocumentation)) {
      this.productDocumentationListSummary = this.item.productDocumentation.length + ' items.';
    }
  }

  private createAttachmentList(): void {
    this.attachments = [];
    if (this.item != null && this.item.productDocumentation != null) {
      for (const pdlModelItem of this.item.productDocumentation) {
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
      for (const pdlModelItm of this.item.productDocumentation) {
        fileIds.push(pdlModelItm.documentURL);
      }
      this.itemManagementService.getFileRefsByIds(fileIds)
        .subscribe((fileRefs: FileRef[]) => {
          for (const fileRef of fileRefs) {
            const attachMatch = this.attachments.find(attach => attach.fileRef.fileId === fileRef.fileId);
            if (!this.utilService.isNullOrUndefined(attachMatch) && !this.utilService.isNullOrUndefined(attachMatch.fileRef)) {
              attachMatch.fileRef.uploadDateTime = fileRef.uploadDateTime;
              attachMatch.fileRef.uploadedByName = fileRef.uploadedByName;
              attachMatch.fileRef.fileSize = fileRef.fileSize;
            }
          }
        });
    }
  }

  private addAttachmentToModel(): void {
    if (this.item.productDocumentation != null) {
      this.item.productDocumentation = [];
      for (const attachment of this.attachments) {
        const uploadedFile = attachment.fileRef;
        const item = {
          'documentName': attachment.description,
          'fileName': uploadedFile.uploadedFileName,
          'documentType': attachment.category,
          'documentURL': uploadedFile.fileId
        };

        this.item.productDocumentation.push(item);
      }
      this.productDocumentationUpdated.emit(this.item.productDocumentation);
      this.updateProductDocumentationListSummary();
    }
  }

  public addAttachment(newAttachment: Attachment): void {
    this.attachments.push(newAttachment);
    this.addAttachmentToModel();
  }

  public saveAttachment(updatedAttachment: Attachment): void {
    if (this.item.productDocumentation != null) {
      const updatedItem = this.item.productDocumentation.find(doc => doc.documentURL === updatedAttachment.fileRef.fileId);
      updatedItem.fileName = updatedAttachment.fileRef.uploadedFileName;
      updatedItem.documentName = updatedAttachment.description;
      updatedItem.documentType = updatedAttachment.category;

      this.productDocumentationUpdated.emit(this.item.productDocumentation);
      this.updateProductDocumentationListSummary();

      const attachmentToUpdateIdx = this.attachments.findIndex(attach => attach.fileRef.fileId === updatedAttachment.fileRef.fileId);
      this.attachments.splice(attachmentToUpdateIdx, 1, updatedAttachment);
    }
  }

  public removeAttachment(fileId: string): void {
    const index = this.item.productDocumentation.findIndex(doc => doc.documentURL === fileId);
    this.item.productDocumentation.splice(index, 1);
    this.productDocumentationUpdated.emit(this.item.productDocumentation);
    this.updateProductDocumentationListSummary();
  }


  public onEditButtonClicked(): void {
    this.enableEditMode();
  }

  private enableEditMode(): void {
    this.showEditButton = false;
    this.showSaveCancelButtons = true;
    if (this.hasEditPrivileges) {
      this.isReadOnly = false;
    }
  }

  public onSaveButtonClicked(): void {
    this.itemService.updateProductDocumentation(this.itemService.getItemUpdateRequest(this.item))
      .pipe(
        takeUntil(this.destroy$))
      .subscribe(result => {
        this.itemService.resetStates();
        this.itemUpdateService.processItemUpdateResult(result, this.labels);
        this.itemService.selectedItem = result.databaseItem;
        if (result.updatedSuccessfully) {
          this.revertToReadOnlyMode();
        }
      });
  }

  public onCancelButtonClicked(): void {
    this.itemService.cancelEditing();
    this.revertToReadOnlyMode();
  }

  private revertToReadOnlyMode(): void {
    this.isReadOnly = true;
    this.showEditButton = this.determineShowEditButtonState();
    this.showSaveCancelButtons = false;
  }

  private determineShowEditButtonState(): boolean {
    let showEditButton: boolean = false;
    if (this.isReadOnly) {
      showEditButton = this.hasEditPrivileges;
    }
    return showEditButton;
  }

  private onItemChanged(): void {
    this.hasEditPrivileges = this.permissionService.checkElements(this.editItemProductDocumentation);
    if (this.utilService.isNullOrUndefined(this.item) || this.utilService.isNullOrUndefined(this.item.managedByNodeRef)) {
      // do nothing
    } else if ((this.pageDisplayMode === 'catalog') && (this.item.managedByNodeRef.id !== this.loginService.getCurrentUser().profile.managedByNodeRef.id) && (!this.isReadOnly)) {
      this.hasEditPrivileges = false;
    }
    // } else if (this.pageDisplayMode === 'catalog' && this.item.catalogSource === 'CATALOG') {
    //   this.hasEditPrivileges = true;
    // }

    if (this.item.catalogSource === 'ABI') {
      this.hasEditPrivileges = false;
    }

    if (!this.isReadOnly) {
      if (!this.hasEditPrivileges) {
        this.isReadOnly = true;
      }
    }

    this.showEditButton = this.determineShowEditButtonState();
  }
}
