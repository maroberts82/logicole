import {Injectable} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {ContentConstants} from '@lc-constants/*';
import {ToastrService} from 'ngx-toastr';

@Injectable()
export class NotificationService {

  private defaultConfig: any = {
    positionClass: 'toast-top-right'
  };

  private timeOutConfig: any = {
    positionClass: 'toast-top-right',
    timeOut: 15000
  };

  private htmlConfig: any = {
    positionClass: 'toast-top-right',
    enableHtml: true
  };

  constructor(private logger: LoggerService,
              private toastr: ToastrService) {
  }

  public errorMsgWithHtml(msg: string, title?: string): void {
    this.errorMsg(msg, title, this.htmlConfig);
  }

  public errorMsg(msg: string, title?: string, config?: any): void {
    if (!title) {
      title = 'Error';
    }
    if (!config) {
      config = this.defaultConfig;
    }
    setTimeout(() => {
      this.toastr.error(msg, title, config);
    });
  }

  public infoMsg(msg: string, title?: string, config?: any): void {
    if (!title) {
      title = 'Info';
    }
    if (!config) {
      config = this.defaultConfig;
    }
    setTimeout(() => {
      this.toastr.info(msg, title, config);
    });
  }

  public successMsgWithHtml(msg: string, title?: string): void {
    this.successMsg(msg, title, this.htmlConfig);
  }

  public successMsg(msg: string, title?: string, config?: any): void {
    if (!title) {
      title = 'Success';
    }
    if (!config) {
      config = this.defaultConfig;
    }
    if (config === 'timeOut') {
      config = this.timeOutConfig;
    }
    setTimeout(() => {
      this.toastr.success(msg, title, config);
    });
  }

  public throwError(componentName: string, logMsg: string, errResponse: any): void {
    let errMsg = errResponse;
    if (errResponse.statusText) {
      errMsg = errResponse.statusText;
    }
    this.logger.error(componentName + ' - ' + logMsg + ':' + errMsg);
    this.errorMsg(ContentConstants.ERR_MSG);
  }

  public warningMsgWithHtml(msg: string, title?: string): void {
    this.warningMsg(msg, title, this.htmlConfig);
  }

  public warningMsg(msg: string, title?: string, config?: any): void {
    if (!title) {
      title = 'Warning';
    }
    if (!config) {
      config = this.defaultConfig;
    }
    setTimeout(() => {
      this.toastr.warning(msg, title, config);
    });
  }

}
