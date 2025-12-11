import { Injectable } from '@angular/core';
import {InvDestructionMethod} from '../models/inv-destruction-method.model';
import {InvGainType} from '../models/inv-gain-type.model';
import {InvLossType} from '../models/inv-loss-type.model';
import {AccountabilityApiService} from './accountability-api.service';
import {NotificationService} from '@lc-services/*';
import {InvAccountabilityRecord} from '../models/inv-accountability-record.model';

@Injectable({
  providedIn: 'root'
})
export class AccountabilityService {

  public destructionMethods: InvDestructionMethod[] = [];
  public gainTypes: InvGainType[] = [];
  public lossTypes: InvLossType[] = [];


  constructor(private accountabilityApiService: AccountabilityApiService,
              private notificationService: NotificationService) {
    // TODO I dont think this does what is says it does (in inventory service)
    // A service provided in root is essentially a singleton
    this.retrieveGainTypes();
    this.retrieveLossTypes();
    this.retrieveDestructionMethods();

  }



  // TODO are these used / needed?
  public getDestructionMethods() {
    // if we have previously retrieved data, just send back the previously retrieved data
    if (this.destructionMethods.length === 0) {
      return this.accountabilityApiService.getDestructionMethods().toPromise().then(result => {
        this.destructionMethods = result;
        // this.logger.debug(`getDestructionMethods() this.destructionMethods = ${JSON.stringify(this.destructionMethods)}`);
        return this.destructionMethods;
      }, (error) => {
        this.notificationService.errorMsg('There was a problem retrieving the inventory destruction methods.',
          'Error Message', {positionClass: 'toast-top-center'});
        return [];
      });
    } else {
      return Promise.resolve(this.destructionMethods);
    }
  }

  public getGainTypes() {
    // if we have previously retrieved data, just send back the previously retrieved data
    if (this.gainTypes.length === 0) {
      return this.accountabilityApiService.getGainTypes().toPromise().then(result => {
        this.gainTypes = result;
        // this.logger.debug(`getGainTypes() this.gainTypes = ${JSON.stringify(this.gainTypes)}`);
        return this.gainTypes;
      }, (error) => {
        this.notificationService.errorMsg('There was a problem retrieving the inventory gain types.',
          'Error Message', {positionClass: 'toast-top-center'});
        return [];
      });
    } else {
      return Promise.resolve(this.gainTypes);
    }
  }

  public recordCommercialReturn(accountabilityRecord: InvAccountabilityRecord) {
    return this.accountabilityApiService.recordCommercialReturn(accountabilityRecord).toPromise().then(result => {
      return result;
    });
  }

  public recordCustomerReturn(accountabilityRecord: InvAccountabilityRecord) {
    return this.accountabilityApiService.recordCustomerReturn(accountabilityRecord).toPromise().then(result => {
      return result;
    });
  }

  public recordDestruction(accountabilityRecord: InvAccountabilityRecord) {
    return this.accountabilityApiService.recordDestruction(accountabilityRecord).toPromise().then(result => {
      return result;
    });
  }

  public recordGain(accountabilityRecord: InvAccountabilityRecord) {
    return this.accountabilityApiService.recordGain(accountabilityRecord).toPromise().then(result => {
    });
  }

  public recordLoss(accountabilityRecord: InvAccountabilityRecord) {
    return this.accountabilityApiService.recordLoss(accountabilityRecord).toPromise().then(result => {
      return result;
    });
  }

  public recordTransfer(accountabilityRecord: InvAccountabilityRecord) {
    return this.accountabilityApiService.transferQuantity(accountabilityRecord).toPromise().then(result => {
      return result;
    });
  }

  public retrieveDestructionMethods() {
    this.accountabilityApiService.getDestructionMethods().toPromise().then(result => {
      this.destructionMethods = result;
    }, (error) => {
      this.destructionMethods = [];
    });
  }

  public retrieveGainTypes() {
    this.accountabilityApiService.getGainTypes().toPromise().then(result => {
      this.gainTypes = result;
    }, (error) => {
      this.gainTypes = [];
    });
  }

  public retrieveLossTypes() {
    this.accountabilityApiService.getLossTypes().toPromise().then(result => {
      this.lossTypes = result;
    }, (error) => {
      this.lossTypes = [];
    });
  }
  // Retrieve and get are the same
  // public getLossTypes() {
  //   // if we have previously retrieved data, just send back the previously retrieved data
  //   if (this.lossTypes.length === 0) {
  //     return this.accountabilityApiService.getLossTypes().toPromise().then(result => {
  //       this.lossTypes = result;
  //       // this.logger.debug(`getLossTypes() this.lossTypes = ${JSON.stringify(this.lossTypes)}`);
  //       return this.lossTypes;
  //     }, (error) => {
  //       this.notificationService.errorMsg('There was a problem retrieving the inventory loss types.',
  //         'Error Message', {positionClass: 'toast-top-center'});
  //       return [];
  //     });
  //   } else {
  //     return Promise.resolve(this.lossTypes);
  //   }
  // }
  //







}
