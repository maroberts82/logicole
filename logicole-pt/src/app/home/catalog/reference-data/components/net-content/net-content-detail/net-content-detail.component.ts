import {Component, EventEmitter, Input, OnInit, Output, ViewChild} from '@angular/core';
import {NetContentTextList} from '../../../../models/net-content-text-list.model';
import {NgForm} from '@angular/forms';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';
import {AbiStagingManagementApiService} from '../../../../../jmlfdc-admin/abi-management/services/abi-staging-management-api.service';
import {finalize, takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';

@Component({
  selector: 'lc-net-content-detail',
  templateUrl: './net-content-detail.component.html'
})
export class NetContentDetailComponent implements OnInit {

  @ViewChild(NgForm) public netContentForm: NgForm;

  private readonly NEW_NET_CONTENT = 'Add New Net Content';
  private readonly EXISTING_NET_CONTENT = 'Edit Net Content';

  @Input() public netContent: NetContentTextList;
  @Output() public canceled: EventEmitter<string> = new EventEmitter();
  @Output() public saved: EventEmitter<NetContentTextList> = new EventEmitter();
  @Output() public deleted: EventEmitter<NetContentTextList> = new EventEmitter();

  private destroy$: Subject<boolean> = new Subject<boolean>();
  public isLoading: boolean = false;
  public title: string = this.EXISTING_NET_CONTENT;
  public isNewNetContent: boolean = true;
  public visibility: boolean;

  constructor(private abiStagingManagementApiService: AbiStagingManagementApiService,
              private notificationService: NotificationService,
              private utilService: UtilService) {
  }

  public ngOnInit() {
    this.visibility = false;
    if (!this.netContent) {
      this.netContent = new NetContentTextList();
      this.title = this.NEW_NET_CONTENT;
    }
  }

  public setType(isNew: boolean) {
    this.isNewNetContent = isNew;
    this.title = this.isNewNetContent ? this.NEW_NET_CONTENT : this.EXISTING_NET_CONTENT;
  }

  public setVisibility(visibility: boolean) {
    this.visibility = visibility;
  }

  public cancel() {
    this.visibility = false;
    this.canceled.emit('canceled');
  }

  public submit() {
    if (this.netContentForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.netContentForm));
    } else {
      this.saved.emit(this.netContent);
    }
  }

  public delete() {
    this.deleted.emit(this.netContent);
  }

  public applyRules() {
    this.netContent.name = this.netContent.name.trim();
  }
}
