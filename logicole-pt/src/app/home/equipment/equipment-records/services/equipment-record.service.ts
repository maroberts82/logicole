import {Injectable} from '@angular/core';

@Injectable()
export class EquipmentRecordService {

  constructor() {
  }

  public convertConditionCodeToString(conditionCode: string) {
    let returnString: string = conditionCode;
    switch (returnString) {
      case 'A' : {
        return returnString = 'SERVICEABLE (ISSUABLE WITHOUT QUALIFICATION)';
      }
      case 'B' : {
        return returnString = 'SERVICEABLE (ISSUABLE WITH QUALIFICATION)';
      }
      case 'C' : {
        return returnString = 'SERVICEABLE (PRIORITY ISSUE)';
      }
      case 'D' : {
        return returnString = 'SERVICEABLE (TEST/MODIFICATION)';
      }
      case 'E' : {
        return returnString = 'UNSERVICEABLE (LIMITED RESTORATION)';
      }
      case 'F' : {
        return returnString = 'UNSERVICEABLE (REPARABLE)';
      }
      case 'G' : {
        return returnString = 'UNSERVICEABLE (INCOMPLETE)';
      }
      case 'H' : {
        return returnString = 'UNSERVICEABLE (CONDEMNED)';
      }
      case 'J' : {
        return returnString = 'SUSPENDED (IN STOCK)';
      }
      case 'K' : {
        return returnString = 'SUSPENDED (RETURNS)';
      }
      case 'L': {
        return returnString = 'SUSPENDED (LITIGATION)';
      }
      case 'M' : {
        return returnString = 'SUSPENDED (IN WORK)';
      }
      case 'N' : {
        return returnString = 'SUSPENDED (AMMUNITION SUITABLE FOR EMERGENCY COMBAT USE ONLY)';
      }
      case 'P' : {
        return returnString = 'UNSERVICEABLE (RECLAMATION)';
      }
      case 'Q' : {
        return returnString = 'SUSPENDED (QUALITY DEFICIENT EXHIBITS)';
      }
      case 'R' : {
        return returnString = 'SUSPENDED (RECLAIMED ITEMS AWAITING CONDITION DETERMINATION)';
      }
      case 'S' : {
        return returnString = 'UNSERVICEABLE (SCRAP)';
      }
      default: {
        return returnString = 'UNKNOWN';
      }
    }
  }
}
