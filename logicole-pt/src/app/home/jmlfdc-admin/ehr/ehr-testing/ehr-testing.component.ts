import { Component, OnInit } from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {EhrExternalApiService} from '../services/ehr-external-api.service';
import {LoginService, NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../services/util.service';
import {EhrPurchaseOrder} from '../../../communications/ehr-messages/models/ehr-purchase-order.model';

@Component({
  selector: 'ehr-testing',
  templateUrl: './ehr-testing.component.html',
  styles: []
})
export class EhrTestingComponent implements OnInit {

  constructor(private logger: LoggerService, private utilService: UtilService,
              public loginService: LoginService,
              public notificationService: NotificationService,
              private ehrExternalApiService: EhrExternalApiService) { }



  public poValue: string = '';
  public poResponse: string = '';

  public ngOnInit() {
  }

  public submitPO() {

    const po: EhrPurchaseOrder  = JSON.parse(this.poValue);

    this.ehrExternalApiService.submitPO(this.poValue).subscribe( resp => {
      this.poResponse = JSON.stringify(resp, null, 4);
    });
  }
}
