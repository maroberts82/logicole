import {Component, OnInit, Input, OnDestroy} from '@angular/core';
import {RequestSection} from '../../constants/request-section';
import {RequestService} from '../../services/request.service';
import {ElementConstants} from '@lc-constants/*';
import {UtilService} from '../../../../../services/util.service';
import {Subject} from 'rxjs';
import {PermissionService} from '../../../../../services/permission.service';

@Component({
  selector: 'lc-acquisition-content',
  templateUrl: './acquisition-content.component.html'
})
export class AcquisitionContentComponent implements OnInit, OnDestroy {

  public acquisitionContentName = RequestSection.ACQUISITION_INFORMATION;
  public reviewName: string = ElementConstants.EQUIP_REQUESTS_CONSULTANT;

  public canEditPrioritization: boolean = false;

  @Input() public isPrintView: boolean = false;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public permissionService: PermissionService,
              public requestService: RequestService,
              public utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.canEditPrioritization = this.permissionService.checkElements(ElementConstants.EQUIP_REQUEST_EDIT_PRIORITIZATION);
    this.requestService.verifyAcquisitionComplete();
    this.subscribeToRequiredAttachmentCheck();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private subscribeToRequiredAttachmentCheck(): void {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.requestService.checkAttachments$,
      this.verifyAcquisitionComplete.bind(this));
  }

  private verifyAcquisitionComplete(): void {
    this.requestService.verifyAcquisitionComplete();
  }

}
