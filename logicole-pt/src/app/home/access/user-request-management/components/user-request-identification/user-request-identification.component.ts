import {Component, EventEmitter, Input, OnInit, Output, ViewChild} from '@angular/core';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {UserRequest} from '../../models/user-request.model';
import {UserRequestManagementService} from './../../services/user-request-management.service';
import {UtilService} from '../../../../../services/util.service';
import {ContentConstants} from '../../../../../constants';
import {NgForm} from '@angular/forms';

@Component({
  selector: 'lc-user-request-identification',
  templateUrl: './user-request-identification.component.html'
})
export class UserRequestIdentificationComponent implements OnInit {

  @Input() public candidateMode: boolean; // will be used when a candidate comes in to fill out their user request info
  @Input() public editingIdentification: boolean;
  @Output() public editingIdentificationChange: EventEmitter<boolean> = new EventEmitter<boolean>();

  @ViewChild('userRequestIdentificationForm') public userRequestIdentificationForm: NgForm;

  public minDate: Date = new Date();

  public constantDateFormat: string = ContentConstants.STANDARD_DATE_FORMAT;
  public constantDatePlaceholder: string = ContentConstants.STANDARD_DATE_PLACEHOLDER;

  public userRequestEdit: UserRequest;

  constructor(private logger: LoggerService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              public userRequestManagementService: UserRequestManagementService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.syncUserRequestEdit();
  }

  public goBack(): void {
    this.navigationService.back();
  }

  public syncUserRequestEdit(): void {
    this.userRequestEdit = this.utilService.deepCopy(this.userRequestManagementService.userRequest);
  }
}
