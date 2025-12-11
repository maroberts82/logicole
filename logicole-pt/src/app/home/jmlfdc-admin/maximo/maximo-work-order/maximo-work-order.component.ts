import {Component, OnInit} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {LoginService, NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../services/util.service';
import {MaximoExternalApiService} from '../services/maximo-external-api.service';
import {ElementConstants} from '../../../../constants';

@Component({
  selector: 'maximo-work-order',
  templateUrl: './maximo-work-order.component.html',
  styles: []
})
export class MaximoWorkOrderComponent implements OnInit {

  constructor(private logger: LoggerService, private utilService: UtilService,
              public loginService: LoginService,
              public notificationService: NotificationService,
              private maximoExternalApiService: MaximoExternalApiService) { }


  private initialResponseMessage: string = 'Enter CMMS Work Order XML and click the Save button.';
  public woValue: string = '';
  public woResponse: string = this.initialResponseMessage;
  public woElement: string = ElementConstants.MAXIMO_WORK_ORDER;
  public xmlPattern: string = '%%MAXIMO_XML%%';
  public woJsonString: string = '{ "cmmsXml" : "' + this.xmlPattern + '" }';

  public ngOnInit() {
  }


  public submitWO() {
    if (this.woValue) {
      if (this.woValue.trim().startsWith('<')) {
        this.woJsonString = this.woJsonString.replace(this.xmlPattern, this.woValue.trim());
      } else {
        this.woJsonString = this.woValue.trim();
      }
      this.maximoExternalApiService.submitWOAsJson(this.woJsonString).subscribe(resp => {
        this.woResponse = resp;
      }, error => {
        this.woResponse = 'The CMMS Work Order XML is invalid and was not accepted by LogiCole.';
      });
    } else {
      this.woResponse = 'Please enter Work Order XML.';
    }
  }

  public clearFields() {
    this.woValue = '';
    this.woResponse = this.initialResponseMessage;

  }
}
