import { OnDestroy } from '@angular/core';
import { Component, OnInit } from '@angular/core';
import { Subject } from 'rxjs';
import {OrganizationService} from '../../services/organization.service';
import {Attachment, LcNodeTree, Organization} from '@lc-app-models';
import { takeUntil } from 'rxjs/operators';
import {NotificationService} from '@lc-services/*';
import {DmlesSimpleTreeService} from '@lc-common-components';

@Component({
  selector: 'lc-organization-data-upload',
  templateUrl: './organization-data-upload.component.html'

})
export class OrganizationDataUploadComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public attachment: Attachment = null;
  public maxUploadSize: number = 104857600;
  public allowedFileExtensions: Array<string> = ['.xlsx'];
  public organizationName: string = '';

  constructor(private organizationService: OrganizationService,
              private notificationService: NotificationService,
              private simpleTreeService: DmlesSimpleTreeService<Organization>) { }

  public ngOnInit(): void {
    this.setupSimpleTree();
  }

  public saveAttachment(attachment: Attachment): void {

    this.organizationService.importNodeFile(attachment)
      .pipe(takeUntil(this.destroy$))
      .subscribe((_) => {
        this.notificationService.successMsg('Imported Data File');
      });

  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private setupSimpleTree(): void {
    this.simpleTreeService.setCurrentNodeId(null);
    this.simpleTreeService.nodeClicked
      .pipe(takeUntil(this.destroy$))
      .subscribe(org => {
        this.onNodeClicked(org);
      });
  }

  private onNodeClicked(row: LcNodeTree<Organization>): void {
    const rowData = row;
    if (rowData.data) {
      this.organizationName = rowData.data.name;
    }


  }



}
