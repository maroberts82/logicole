import {Component, EventEmitter, Input, OnInit, Output} from '@angular/core';
import {Attachment} from '@lc-app-models';
import {ServiceRequestService} from '../../services/service-request.service';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';

@Component({
  selector: 'lc-service-request-attachments-content',
  templateUrl: './service-request-attachments-content.component.html'
})
export class ServiceRequestAttachmentsContentComponent implements OnInit {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Input()
  public attachments: Attachment[];
  @Input()
  public isReadOnly: boolean;
  @Output()
  public saveAttachment: EventEmitter<Attachment> = new EventEmitter<Attachment>();
  @Output()
  public addAttachment: EventEmitter<Attachment> = new EventEmitter<Attachment>();
  @Output()
  public removeAttachment: EventEmitter<string> = new EventEmitter<string>();

  public maxFileSize: number;
  public documentTypes: string[] = [];

  constructor(public serviceRequestService: ServiceRequestService) {
  }

  public ngOnInit(): void {
    this.serviceRequestService.getMaxUploadSize().pipe(
      takeUntil(this.destroy$)
    ).subscribe(value => this.maxFileSize = value);

    this.serviceRequestService.getDocumentTypes().pipe(
      takeUntil(this.destroy$)
    ).subscribe((result) => this.documentTypes = result);
  }

  public onSaveAttachment(attachment: Attachment): void {
    this.saveAttachment.emit(attachment);
  }

  public onAddAttachment(attachment: Attachment): void {
    this.addAttachment.emit(attachment);
  }

  public onRemoveAttachment(fileId: string): void {
    this.removeAttachment.emit(fileId);
  }
}
