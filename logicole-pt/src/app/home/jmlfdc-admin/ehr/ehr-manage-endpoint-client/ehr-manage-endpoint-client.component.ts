import { Component, OnInit } from '@angular/core';
import {NotificationService} from '@lc-services/*';
import {CommunicationsEhrApiService} from '../../../communications/ehr-messages/services/communications-ehr-api.service';
import {EhrEndpoint} from '../../../communications/models/ehr-endpoint.model';
import {UtilService} from '../../../../services/util.service';

@Component({
  selector: 'lc-ehr-manage-endpoint-client',
  templateUrl: './ehr-manage-endpoint-client.component.html',
  styleUrls: []
})
export class EhrManageEndpointClientComponent implements OnInit {

  public ehrEndpoint: EhrEndpoint = new EhrEndpoint();
  public ehrEndpointCopy: EhrEndpoint;
  public editEndpoint: boolean = false;

  constructor(private communicationsEhrApiService: CommunicationsEhrApiService,
              private notificationService: NotificationService,
              private utilService: UtilService) { }

  public ngOnInit() {
    this.editEndpoint = false;
    this.communicationsEhrApiService.getEhrEndpoint().subscribe((record) => {
      this.ehrEndpoint = record;
    });
  }

  public goToEditEndpoint(): void {
    this.editEndpoint = true;
    this.ehrEndpointCopy = this.utilService.deepCopy(this.ehrEndpoint);
  }

  public cancelEdit(): void {
    this.editEndpoint = false;
    this.ehrEndpoint = this.ehrEndpointCopy;
  }

  public saveEndpoint(): void {
    this.communicationsEhrApiService.saveEhrEndpoint(this.ehrEndpoint).subscribe((record) => {
      this.ehrEndpoint = record;
      this.notificationService.successMsg('Endpoint Client saved');
      this.editEndpoint = false;
    });
  }

  public isValid(): boolean {
    return true;
  }
}
