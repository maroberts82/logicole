import {Component, OnInit, ViewChild} from '@angular/core';
import {CurrencyPipe, DecimalPipe} from '@angular/common';
import {NotificationService} from '@lc-services/*';
import {Transition} from '@uirouter/angular';
import {RouteConstants} from '@lc-constants/*';
import {EquipmentRecord} from '../../models/equipment-record.model';
import {EquipmentRecordSearchService} from '../../services/equipment-record-search.service';
import {EquipmentRecordService} from '../../services/equipment-record.service';

@Component({
  selector: 'lc-equipment-record-details',
  templateUrl: './equipment-record-details.component.html',
  styleUrls: ['./equipment-record-details.component.scss'],
  providers: [DecimalPipe]
})

export class EquipmentRecordDetailsComponent implements OnInit {

  public equipmentRecordsPage = RouteConstants.DMLSS_EQUIPMENT_RECORDS.name;
  public currentEquipmentRecord: EquipmentRecord;

  constructor(private currencyPipe: CurrencyPipe,
              private decimalPipe: DecimalPipe,
              private equipmentRecordSearchService: EquipmentRecordSearchService,
              private equipmentRecordService: EquipmentRecordService,
              private notificationService: NotificationService,
              private transition: Transition) {
  }

  public ngOnInit() {
    this.currentEquipmentRecord = new EquipmentRecord();
    this.equipmentRecordSearchService.getEquipmentRecord(this.transition.params().dodaac, this.transition.params().meId).subscribe(record => {
      this.currentEquipmentRecord = this.parseEquipmentRecord(record);
    });
  }

  // TODO get all this from the BT via a DTO object
  private parseEquipmentRecord(equipmentRecord: any) {
    const parsedEquipmentRecord = new EquipmentRecord();
    parsedEquipmentRecord.meId = equipmentRecord.meId;

    if (null == parsedEquipmentRecord.meId) {
      parsedEquipmentRecord.errorRecord = true;
      this.notificationService.warningMsg('No Record Details Found');
    }

    //  ***Equipment Record Details Header***
    if (parsedEquipmentRecord.errorRecord) {
      parsedEquipmentRecord.mtfOrgID = 'N/A';
      parsedEquipmentRecord.orgID = 'N/A';
//      parsedEquipmentRecord.meEcnId = 'N/A';
      parsedEquipmentRecord.itemId = 'N/A';
//      parsedEquipmentRecord.deviceText = 'N/A';
//      parsedEquipmentRecord.shortItemDescription = 'N/A';
      parsedEquipmentRecord.equipmentStatus = 'N/A';
    } else {
      parsedEquipmentRecord.mtfOrgID = equipmentRecord.mtfOrgID;
      parsedEquipmentRecord.meEcnId = equipmentRecord.meEcnId;
      parsedEquipmentRecord.itemId = equipmentRecord.itemId;
      parsedEquipmentRecord.deviceClassText = equipmentRecord.deviceClassText;
      parsedEquipmentRecord.deviceText = equipmentRecord.deviceText;
//      parsedEquipmentRecord.shortItemDescription = equipmentRecord.shortItemDescription;
      parsedEquipmentRecord.equipmentStatus = (equipmentRecord.deleteInd === 'N') ? 'Active' : 'Inactive';
    }
    //  ***End of Equipment Record Details Header***

    //  ***Main Tab***
    //  Manufacturer Information
    parsedEquipmentRecord.manufacturer = equipmentRecord.manufacturer;
    parsedEquipmentRecord.equipmentManufacturer = equipmentRecord.equipmentManufacturer;
    parsedEquipmentRecord.commonModel = equipmentRecord.commonModel;
    parsedEquipmentRecord.nameplateModel = equipmentRecord.nameplateModel;
    parsedEquipmentRecord.meMfgSerialId = equipmentRecord.meMfgSerialId;

//    parsedEquipmentRecord.dmlesModifiedDate = equipmentRecord.dmlesModifiedDate;
    parsedEquipmentRecord.acquisitionDate = (equipmentRecord.acquisitionDate) ? new Date(equipmentRecord.acquisitionDate) : null;
    parsedEquipmentRecord.acquisitionCost = equipmentRecord.acquisitionCost;
 //   parsedEquipmentRecord.totalAqcCost = equipmentRecord.totalAqcCost;
//    if (null != equipmentRecord.devclfExpctnQty) {
//      parsedEquipmentRecord.devclfExpctnQty = equipmentRecord.devclfExpctnQty + ' YEARS';
//    }
 //   parsedEquipmentRecord.accessControlNumber = equipmentRecord.accessControlNumber;
 //   parsedEquipmentRecord.commodityClass = equipmentRecord.commodityClass;

    //  Equipment Information
 //   parsedEquipmentRecord.product = equipmentRecord.product;
    const equipmentTypeCode = equipmentRecord.systemType;
    parsedEquipmentRecord.equipmentType = this.convertEquipmentTypeCodeToString(equipmentTypeCode);

    parsedEquipmentRecord.systemEcn = equipmentRecord.systemEcn;

    const accountingStatusCode = equipmentRecord.equipAccountingStatusCd;
    parsedEquipmentRecord.accountingStatus = this.convertAccountingStatusCodeToString(accountingStatusCode);

    const conditionCode = equipmentRecord.supplyCond;
    parsedEquipmentRecord.condition = this.convertConditionCodeToString(conditionCode);
    const ownershipCode = equipmentRecord.ownership;
    parsedEquipmentRecord.ownership = this.convertOwnershipCodeToString(ownershipCode);
    const accountingStatusDate = equipmentRecord.meAccountingStatusDt;
    parsedEquipmentRecord.accountingStatusDate = (accountingStatusDate) ? new Date(accountingStatusDate) : null;

//    parsedEquipmentRecord.eiAccntblCd = equipmentRecord.eiAccntblCd;
//    parsedEquipmentRecord.eiMaintReqrCd = equipmentRecord.eiMaintReqrCd;

    //  Owner-Custodian Information
//    parsedEquipmentRecord.mtfOrgNM = equipmentRecord.mtfOrgNM;
//    parsedEquipmentRecord.custOrgNM = equipmentRecord.custOrgNM;
    parsedEquipmentRecord.orgID = equipmentRecord.orgID;
    parsedEquipmentRecord.custodianName = equipmentRecord.custodianName;
    parsedEquipmentRecord.custodianPhone = equipmentRecord.custodianPhone;
//    parsedEquipmentRecord.subCustodianName = equipmentRecord.subCustodianName;
//    parsedEquipmentRecord.subCustodianPH = equipmentRecord.subCustodianPH;

    //  Assemblage Information
//    parsedEquipmentRecord.assemblyOrgNM = equipmentRecord.assemblyOrgNM;
//    parsedEquipmentRecord.assmDescrDetail = equipmentRecord.assmDescrDetail;
//    parsedEquipmentRecord.assmNumDetail = equipmentRecord.assmNumDetail;
    //  ***End Main Tab***

    //  ***Loan Tab ***
      const onLoanDate = (equipmentRecord.onlnEquipLoanDt) ? new Date(equipmentRecord.onlnEquipLoanDt) : null;
      const daysOnLoan = (equipmentRecord.onlnEquipDayQty) ? parseInt(equipmentRecord.onlnEquipDayQty, 10) : 0;
      if (onLoanDate) {
        onLoanDate.setDate(onLoanDate.getDate() + daysOnLoan);
        parsedEquipmentRecord.loanReturnDate = onLoanDate;
      } else {
        parsedEquipmentRecord.loanReturnDate = null;
      }

    parsedEquipmentRecord.equipmentReturnDate = (equipmentRecord.equipmentReturnDate) ? new Date(equipmentRecord.equipmentReturnDate) : null;

//    parsedEquipmentRecord.rankGrade = equipmentRecord.rankGrade;

      //  Inventory Information

//      parsedEquipmentRecord.eqpmtInvMthdTx = equipmentRecord.eqpmtInvMthdTx;
//      parsedEquipmentRecord.eqptInvReasonTx = equipmentRecord.eqptInvReasonTx;

      //  Electronic Health Records Information
//      parsedEquipmentRecord.sendToEhr = equipmentRecord.sendToEhr;
      parsedEquipmentRecord.ehrAddedDate = equipmentRecord.ehrAddedDate;
      parsedEquipmentRecord.ehrDeletedDate = equipmentRecord.ehrDeletedDate;
      parsedEquipmentRecord.ehrModifiedDate = equipmentRecord.ehrModifiedDate;
//      parsedEquipmentRecord.enterpriseProductIdentifier = equipmentRecord.enterpriseProductIdentifier;
      parsedEquipmentRecord.ehrPreviousEnterpriseProductIdentifier = equipmentRecord.ehrPreviousEnterpriseProductIdentifier;
      parsedEquipmentRecord.isEhrEnabled  = equipmentRecord.isEhrEnabled;
      //  *** End of Location & Inventory Tab ***

    //  ***Approval-Acquisition Tab***
//    parsedEquipmentRecord.accessControlNumber = equipmentRecord.accessControlNumber;
//    parsedEquipmentRecord.equipmentRequestId = equipmentRecord.equipmentRequestId;

    // Purchase Information
//    parsedEquipmentRecord.sos = equipmentRecord.sos;

    // Acquisition Information
    parsedEquipmentRecord.acquisitionCost = equipmentRecord.acquisitionCost;

    // UID Information
//    parsedEquipmentRecord.duidTypeDesc = equipmentRecord.duidTypeDesc;
//    parsedEquipmentRecord.duiiStatusDesc = equipmentRecord.duiiStatusDesc;

    // ***End of Approval-Acquisition Tab***

    // ***Maintenance Data Tab***
    // Organizational Support Information
//    parsedEquipmentRecord.maintActivityOrgNm = equipmentRecord.maintActivityOrgNm;

    // Maintenance Schedule Information
 //     parsedEquipmentRecord.rltDescTx = equipmentRecord.rltDescTx;
 //     parsedEquipmentRecord.ertReadinessCdAndText = equipmentRecord.ertReadinessCdAndText;
 //     parsedEquipmentRecord.maintAssmntTyTx = equipmentRecord.maintAssmntTyTx;
 //   parsedEquipmentRecord.mel = equipmentRecord.mel;
//      parsedEquipmentRecord.mrlc = equipmentRecord.mrlc;

//    parsedEquipmentRecord.meDownStatusCd = equipmentRecord.meDownStatusCd;

//    parsedEquipmentRecord.eiTmdeInd = equipmentRecord.eiTmdeInd;

    // *** End of Maintenance Data Tab***

    // ***Network Tab***
    // Network Information
    // parsedEquipmentRecord.networkConnected = equipmentRecord.networkConnected;
    // parsedEquipmentRecord.networkConnectionType = equipmentRecord.networkConnectionType;
    // Network Software Information
    // if (Array.isArray(equipmentRecord.networkSoftware)) {
    //   parsedEquipmentRecord.networkSoftware = equipmentRecord.networkSoftware;
      // for (i = 0; i < equipmentRecord.networkSoftware.length; i++) {
      //   parsedEquipmentRecord.networkSoftware[i] = {};
      //   const dateInstalled = equipmentRecord.networkSoftware[i].dateInstalled;
      //   parsedEquipmentRecord.networkSoftware[i].dateInstalled = (dateInstalled) ? new Date(dateInstalled.slice(0, 10)) : null;
      //
      //   parsedEquipmentRecord.networkSoftware[i].installedBy = equipmentRecord.networkSoftware[i].installedBy;
      //   parsedEquipmentRecord.networkSoftware[i].softwareTitle = equipmentRecord.networkSoftware[i].softwareTitle;
      //   parsedEquipmentRecord.networkSoftware[i].version = equipmentRecord.networkSoftware[i].version;
      // }
    // } else {
    //   parsedEquipmentRecord.networkSoftware = [];
    // }
    // ***End of Network Tab***

    // ***Notes Tab***
    if (Array.isArray(equipmentRecord.notes)) {
      parsedEquipmentRecord.notes = new Array();
      for (let i = 0; i < equipmentRecord.notes.length; i++) {
        parsedEquipmentRecord.notes[i] = {};

        const noteDate = equipmentRecord.notes[i].meNotesDate;
        parsedEquipmentRecord.notes[i].meNotesDate = (noteDate) ? new Date(noteDate.slice(0, 10)) : null;
        parsedEquipmentRecord.notes[i].meNotesText = equipmentRecord.notes[i].meNotesText;
        parsedEquipmentRecord.notes[i].meNoteAuthrNm = equipmentRecord.notes[i].meNoteAuthrNm;
      }
    } else {
      parsedEquipmentRecord.notes = [];
    }
    // ***End of Notes Tab***
    return parsedEquipmentRecord;
  }

  private convertEquipmentTypeCodeToString(equipmentTypeCode: string) {
    let returnString: String = equipmentTypeCode;
    switch (returnString) {
      case 'S' : {
        return returnString = 'SYSTEM';
      }
      case 'C' : {
        return returnString = 'COMPONENT';
      }
      case 'I' : {
        return returnString = 'INDIVIDUAL';
      }
      default: {
        return returnString = equipmentTypeCode;
      }
    }
  }

  private convertAccountingStatusCodeToString(accountingStatusCode: string) {
    let returnString: string = accountingStatusCode;
    switch (returnString) {
      case 'R' : {
        return returnString = 'RECEIVED';
      }
      case 'A' : {
        return returnString = 'AWAITING ACCEPTANCE';
      }
      case 'I' : {
        return returnString = 'AWAITING INSTALLATION';
      }
      case 'S' : {
        return returnString = 'IN SERVICE';
      }
      case 'M' : {
        return returnString = 'REMOVED FROM SERVICE';
      }
      case 'D' : {
        return returnString = 'TRANSFERRED TO DRMO';
      }
      case 'T' : {
        return returnString = 'TRANSFERRED OUT';
      }
      default: {
        return returnString = accountingStatusCode;
      }
    }
  }


  private convertOwnershipCodeToString(ownershipCode: number) {
    const number: number = ownershipCode;
    let returnString = '';
    if (ownershipCode) {
      returnString = ownershipCode.toString();
    }
    switch (number) {
      case 1 : {
        return returnString = 'ORGANIZATIONAL';
      }
      case 2 : {
        return returnString = 'OPERATING LEASED';
      }
      case 3 : {
        return returnString = 'OTHER GOV. OWNED';
      }
      case 4 : {
        return returnString = 'NON-GOV. OWNED';
      }
      case 5 : {
        return returnString = 'CAPITAL LEASED';
      }
      default: {
        return returnString;
      }
    }
  }


  private convertConditionCodeToString(conditionCode: string) {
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
